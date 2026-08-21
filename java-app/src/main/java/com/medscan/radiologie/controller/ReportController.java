package com.medscan.radiologie.controller;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.medscan.radiologie.entities.*;
import com.medscan.radiologie.service.IDoctorService;
import com.medscan.radiologie.service.IReportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

@Controller
@AllArgsConstructor
public class ReportController {

    private final IDoctorService  doctorService;
    private final IReportService  reportService;

    @GetMapping("/reports")
    public String list(@AuthenticationPrincipal UserDetails userDetails,
                       @RequestParam(value = "page", defaultValue = "0") int page,
                       Model model) {
        Doctor   doctor   = doctorService.getDoctorByEmail(userDetails.getUsername());
        Pageable pageable = PageRequest.of(page, 5, Sort.by("validatedAt").descending());
        model.addAttribute("reports", reportService.getReportsByDoctor(doctor, pageable));
        model.addAttribute("doctor",  doctor);
        return "reports";
    }

    // PDF EXPORT with X-ray image embedded
    @GetMapping("/reports/pdf/{id}")
    public void exportPdf(@PathVariable Long id,
                          HttpServletRequest request,
                          HttpServletResponse response) throws IOException {

        DiagnosisReport report = reportService.getReportById(id);
        XRayScan        scan   = report.getXRayScan();

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=MedScan_Report_" + id + ".pdf");

        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        Font titleFont  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font headFont   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font bodyFont   = FontFactory.getFont(FontFactory.HELVETICA, 11);
        Font noteFont   = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9);
        Font labelFont  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        // Header
        document.add(new Paragraph("MedScan AI — Diagnostic Report", titleFont));
        document.add(new Paragraph(" "));

        // Patient & Doctor info
        document.add(new Paragraph("Patient  : " +
                scan.getPatient().getPrenom() + " " + scan.getPatient().getNom(), headFont));
        document.add(new Paragraph("Gender   : " + scan.getPatient().getGender(), bodyFont));
        document.add(new Paragraph("DOB      : " +
                (scan.getPatient().getDateNaissance() != null
                        ? scan.getPatient().getDateNaissance().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        : "N/A"), bodyFont));
        document.add(new Paragraph("Doctor   : " + scan.getDoctor().getFullName() +
                " — " + scan.getDoctor().getHospital(), bodyFont));
        document.add(new Paragraph("Date     : " + report.getValidatedAt().format(fmt), bodyFont));
        document.add(new Paragraph(" "));

        // X-ray image
        if (scan.getImagePath() != null && !scan.getImagePath().isEmpty()) {
            try {

                String filePath = "src/main/resources/static" + scan.getImagePath();

                if (Files.exists(Paths.get(filePath))) {
                    document.add(new Paragraph("Chest X-ray Image :", labelFont));
                    Image xrayImage = Image.getInstance(filePath);
                    xrayImage.scaleToFit(400, 300);
                    xrayImage.setAlignment(Element.ALIGN_CENTER);
                    document.add(xrayImage);
                    document.add(new Paragraph(" "));
                } else {
                    document.add(new Paragraph("X-ray image not found on disk.", noteFont));
                    document.add(new Paragraph(" "));
                }
            } catch (Exception e) {
                document.add(new Paragraph("Could not embed X-ray image: " + e.getMessage(), noteFont));
                document.add(new Paragraph(" "));
            }
        }

        // AI Result
        document.add(new Paragraph("AI Result : " + scan.getAiResult() +
                "  (" + String.format("%.1f", scan.getAiConfidence()) + "% confidence)", headFont));
        document.add(new Paragraph(" "));

        // Gemini explanation
        document.add(new Paragraph("AI Explanation", headFont));
        document.add(new Paragraph(
                scan.getGeminiExplanation() != null ? scan.getGeminiExplanation() : "N/A",
                bodyFont));
        document.add(new Paragraph(" "));

        // Disease tags
        if (scan.getDiseaseTags() != null && !scan.getDiseaseTags().isEmpty()) {
            StringBuilder tags = new StringBuilder("Tags : ");
            scan.getDiseaseTags().forEach(t -> tags.append(t.getName()).append("  "));
            document.add(new Paragraph(tags.toString(), bodyFont));
            document.add(new Paragraph(" "));
        }

        // Doctor notes
        document.add(new Paragraph("Doctor Notes", headFont));
        document.add(new Paragraph(
                report.getDoctorNotes() != null ? report.getDoctorNotes() : "N/A",
                bodyFont));
        document.add(new Paragraph(" "));

        // Final diagnosis
        document.add(new Paragraph("Final Diagnosis : " + report.getFinalDiagnosis(), headFont));
        document.add(new Paragraph(" "));

        // Footer disclaimer
        document.add(new Paragraph(
                "AI is decision support only. Final diagnosis is the responsibility of the signing physician.",
                noteFont));

        document.close();
    }
}
