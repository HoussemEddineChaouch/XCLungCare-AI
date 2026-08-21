package com.medscan.radiologie.controller;

import com.medscan.radiologie.entities.Doctor;
import com.medscan.radiologie.service.IDoctorService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@AllArgsConstructor
public class SettingsController {

    private final IDoctorService doctorService;

    @GetMapping("/settings")
    public String settingsPage(@AuthenticationPrincipal UserDetails userDetails,
                               Model model) {
        model.addAttribute("doctor",
                doctorService.getDoctorByEmail(userDetails.getUsername()));
        return "settings";
    }

    @PostMapping("/settings/save")
    public String saveSettings(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam("fullName")  String fullName,
                               @RequestParam("specialty") String specialty,
                               @RequestParam("hospital")  String hospital) {

        Doctor doctor = doctorService.getDoctorByEmail(userDetails.getUsername());
        doctor.setFullName(fullName);
        doctor.setSpecialty(specialty);
        doctor.setHospital(hospital);
        doctorService.updateDoctor(doctor);
        return "redirect:/settings?saved";
    }

    @GetMapping("/ai-assistant")
    public String aiAssistant(@AuthenticationPrincipal UserDetails userDetails,
                              Model model) {
        model.addAttribute("doctor",
                doctorService.getDoctorByEmail(userDetails.getUsername()));
        return "ai-assistant";
    }
}
