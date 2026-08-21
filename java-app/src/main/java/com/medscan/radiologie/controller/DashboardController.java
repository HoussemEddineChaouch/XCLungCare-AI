package com.medscan.radiologie.controller;

import com.medscan.radiologie.entities.Doctor;
import com.medscan.radiologie.service.IDashboardService;
import com.medscan.radiologie.service.IDoctorService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@AllArgsConstructor
public class DashboardController {

    private final IDoctorService    doctorService;
    private final IDashboardService dashboardService;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails,
                            Model model) {

        Doctor doctor = doctorService.getDoctorByEmail(userDetails.getUsername());

        long   totalPatients  = dashboardService.countPatients(doctor);
        long   totalScans     = dashboardService.countScans(doctor);
        long   pneumoniaCount = dashboardService.countPneumonia(doctor);
        long   todayCount     = dashboardService.countToday(doctor);
        double pneumoniaRate  = totalScans > 0
                ? (pneumoniaCount * 100.0 / totalScans)
                : 0.0;

        model.addAttribute("doctor",        doctor);
        model.addAttribute("totalPatients", totalPatients);
        model.addAttribute("totalScans",    totalScans);
        model.addAttribute("pneumoniaRate", String.format("%.1f", pneumoniaRate));
        model.addAttribute("todayCount",    todayCount);
        model.addAttribute("recentScans",
                dashboardService.getRecentScans(doctor, PageRequest.of(0, 5)));

        return "dashboard";
    }
}
