package com.medscan.radiologie.controller;

import com.medscan.radiologie.entities.Doctor;
import com.medscan.radiologie.service.IDoctorService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@AllArgsConstructor
public class AuthController {

    private final IDoctorService doctorService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("doctor", new Doctor());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("doctor") Doctor doctor,
                           BindingResult result,
                           Model model) {
        // server-side validation
        if (result.hasErrors()) {
            return "register";
        }
        if (doctorService.emailExists(doctor.getEmail())) {
            model.addAttribute("emailError", "This email is already registered.");
            return "register";
        }
        doctorService.registerDoctor(doctor);
        return "redirect:/login?registered";
    }
}
