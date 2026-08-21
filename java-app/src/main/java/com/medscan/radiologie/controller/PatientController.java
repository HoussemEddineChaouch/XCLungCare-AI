package com.medscan.radiologie.controller;

import com.medscan.radiologie.entities.Doctor;
import com.medscan.radiologie.entities.Patient;
import com.medscan.radiologie.entities.XRayScan;
import com.medscan.radiologie.service.IDoctorService;
import com.medscan.radiologie.service.IPatientService;
import com.medscan.radiologie.service.IScanService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@AllArgsConstructor
public class PatientController {

    private final IDoctorService  doctorService;
    private final IPatientService patientService;
    private final IScanService    scanService;

    // --- LIST ---
    @GetMapping("/patients")
    public String list(@AuthenticationPrincipal UserDetails userDetails,
                       @RequestParam(value = "mc",   defaultValue = "") String mc,
                       @RequestParam(value = "page", defaultValue = "0") int page,
                       Model model) {
        Doctor   doctor   = doctorService.getDoctorByEmail(userDetails.getUsername());
        Pageable pageable = PageRequest.of(page, 5, Sort.by("nom").ascending());
        var patients = mc.isEmpty()
                ? patientService.getPatientsByDoctor(doctor, pageable)
                : patientService.searchPatients(doctor, mc, pageable);
        model.addAttribute("patients", patients);
        model.addAttribute("mc",       mc);
        model.addAttribute("doctor",   doctor);
        return "patients";
    }

    // --- ADD form ---
    @GetMapping("/patients/new")
    public String addForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("patient", new Patient());
        model.addAttribute("doctor",  doctorService.getDoctorByEmail(userDetails.getUsername()));
        return "patient-form";
    }

    // --- SAVE new patient ---
    @PostMapping("/patients/save")
    public String save(@AuthenticationPrincipal UserDetails userDetails,
                       @Valid @ModelAttribute("patient") Patient patient,
                       BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("doctor", doctorService.getDoctorByEmail(userDetails.getUsername()));
            return "patient-form";
        }
        Doctor doctor = doctorService.getDoctorByEmail(userDetails.getUsername());
        patient.setDoctor(doctor);
        patientService.savePatient(patient);
        return "redirect:/patients";
    }

    // --- EDIT form ---
    @GetMapping("/patients/edit/{id}")
    public String editForm(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails userDetails,
                           Model model) {
        model.addAttribute("patient", patientService.getPatientById(id));
        model.addAttribute("doctor",  doctorService.getDoctorByEmail(userDetails.getUsername()));
        return "patient-form";
    }

    // --- UPDATE ---
    @PostMapping("/patients/update")
    public String update(@AuthenticationPrincipal UserDetails userDetails,
                         @Valid @ModelAttribute("patient") Patient patient,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("doctor", doctorService.getDoctorByEmail(userDetails.getUsername()));
            return "patient-form";
        }
        Doctor doctor = doctorService.getDoctorByEmail(userDetails.getUsername());
        patient.setDoctor(doctor);
        patientService.updatePatient(patient);
        return "redirect:/patients";
    }

    // --- DELETE ---
    @GetMapping("/patients/delete/{id}")
    public String delete(@PathVariable Long id) {
        patientService.deletePatient(id);
        return "redirect:/patients";
    }

    // --- VIEW detail (no scan selected) ---
    // NOTE: this must come AFTER all fixed-path routes like /new, /edit/{id}, /delete/{id}
    @GetMapping("/patients/{id}")
    public String detail(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         Model model) {
        Doctor         doctor  = doctorService.getDoctorByEmail(userDetails.getUsername());
        Patient        patient = patientService.getPatientById(id);
        List<XRayScan> scans   = scanService.getScansByPatient(patient);
        model.addAttribute("doctor",       doctor);
        model.addAttribute("patient",      patient);
        model.addAttribute("scans",        scans);
        model.addAttribute("selectedScan", null);
        return "patient-detail";
    }

    // --- VIEW detail with a specific scan selected ---
    @GetMapping("/patients/{pid}/scans/{sid}")
    public String detailWithScan(@PathVariable Long pid,
                                 @PathVariable Long sid,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 Model model) {
        Doctor         doctor  = doctorService.getDoctorByEmail(userDetails.getUsername());
        Patient        patient = patientService.getPatientById(pid);
        List<XRayScan> scans   = scanService.getScansByPatient(patient);
        XRayScan       selected = scanService.getScanById(sid);
        model.addAttribute("doctor",       doctor);
        model.addAttribute("patient",      patient);
        model.addAttribute("scans",        scans);
        model.addAttribute("selectedScan", selected);
        return "patient-detail";
    }
}