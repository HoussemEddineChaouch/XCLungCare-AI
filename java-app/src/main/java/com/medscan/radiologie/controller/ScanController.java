package com.medscan.radiologie.controller;

import com.medscan.radiologie.dao.DiseaseTagRepository;
import com.medscan.radiologie.entities.*;
import com.medscan.radiologie.service.*;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.*;

@Controller
@AllArgsConstructor
public class ScanController {

    private final IDoctorService       doctorService;
    private final IPatientService      patientService;
    private final IScanService         scanService;
    private final IGeminiService       geminiService;
    private final DiseaseTagRepository diseaseTagRepository;
    private final IReportService       reportService;

    // --- LIST ---
    @GetMapping("/scans")
    public String list(@AuthenticationPrincipal UserDetails userDetails,
                       @RequestParam(value = "page", defaultValue = "0") int page,
                       Model model) {
        Doctor   doctor   = doctorService.getDoctorByEmail(userDetails.getUsername());
        Pageable pageable = PageRequest.of(page, 5, Sort.by("scanDate").descending());

        model.addAttribute("scans",        scanService.getScansByDoctor(doctor, pageable));
        model.addAttribute("patients",     patientService.getPatientsByDoctor(doctor, Pageable.unpaged()));
        model.addAttribute("tags",         diseaseTagRepository.findAll());
        model.addAttribute("doctor",       doctor);
        model.addAttribute("selectedScan", null);
        return "scans";
    }

    // --- UPLOAD + AI ANALYSIS (no Gemini, no tags here) ---
    @PostMapping("/scans/upload")
    public String upload(@AuthenticationPrincipal UserDetails userDetails,
                         @RequestParam("patientId")  Long          patientId,
                         @RequestParam("imageFile")  MultipartFile imageFile) {

        Doctor  doctor  = doctorService.getDoctorByEmail(userDetails.getUsername());
        Patient patient = patientService.getPatientById(patientId);

        // Step 1 — save image to disk
        String imagePath = scanService.saveImage(imageFile);

        // Step 2 — call Flask: prediction + confidence only
        Map<String, Object> aiResult  = scanService.callFlaskAI(imageFile);
        String prediction = (String) aiResult.getOrDefault("prediction", "UNKNOWN");
        double confidence = ((Number) aiResult.getOrDefault("confidence", 0.0)).doubleValue();

        // Step 3 — build and persist XRayScan
        // tags = empty, geminiExplanation = null — both set later by doctor
        XRayScan scan = XRayScan.builder()
                .imagePath(imagePath)
                .aiResult(prediction)
                .aiConfidence(confidence)
                .geminiExplanation(null)
                .status("ANALYZED")
                .scanDate(LocalDateTime.now())
                .patient(patient)
                .doctor(doctor)
                .diseaseTags(new ArrayList<>())
                .build();

        XRayScan saved = scanService.saveScan(scan);
        return "redirect:/scans/" + saved.getId();
    }

    // --- VIEW single scan detail ---
    @GetMapping("/scans/{id}")
    public String viewScan(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails userDetails,
                           Model model) {
        Doctor   doctor   = doctorService.getDoctorByEmail(userDetails.getUsername());
        Pageable pageable = PageRequest.of(0, 5, Sort.by("scanDate").descending());

        model.addAttribute("scans",        scanService.getScansByDoctor(doctor, pageable));
        model.addAttribute("patients",     patientService.getPatientsByDoctor(doctor, Pageable.unpaged()));
        model.addAttribute("tags",         diseaseTagRepository.findAll());
        model.addAttribute("doctor",       doctor);
        model.addAttribute("selectedScan", scanService.getScanById(id));
        return "scans";
    }

    // --- GET AI EXPLANATION ON DEMAND ---
    @PostMapping("/scans/{id}/explain")
    public String explain(@PathVariable Long id) {
        XRayScan scan = scanService.getScanById(id);
        String explanation = geminiService.explainResult(scan.getAiResult(), scan.getAiConfidence());
        scan.setGeminiExplanation(explanation);
        scanService.saveScan(scan);
        return "redirect:/scans/" + id;
    }

    // --- VALIDATE scan + create DiagnosisReport ---
    @PostMapping("/scans/validate/{id}")
    public String validate(@PathVariable Long id,
                           @RequestParam("doctorNotes")                          String     doctorNotes,
                           @RequestParam("finalDiagnosis")                       String     finalDiagnosis,
                           @RequestParam(value = "tagIds", required = false) List<Long> tagIds) {

        XRayScan scan = scanService.getScanById(id);
        scan.setStatus("REVIEWED");

        // Doctor assigns tags at validation time
        List<DiseaseTag> tags = new ArrayList<>();
        if (tagIds != null && !tagIds.isEmpty()) {
            tags = diseaseTagRepository.findAllById(tagIds);
        }
        scan.setDiseaseTags(tags);
        scanService.saveScan(scan);

        DiagnosisReport report = DiagnosisReport.builder()
                .doctorNotes(doctorNotes)
                .finalDiagnosis(finalDiagnosis)
                .validatedAt(LocalDateTime.now())
                .xRayScan(scan)
                .build();

        reportService.saveReport(report);
        return "redirect:/reports";
    }

    // --- DELETE ---
    @GetMapping("/scans/delete/{id}")
    public String delete(@PathVariable Long id) {
        scanService.deleteScan(id);
        return "redirect:/scans";
    }
}