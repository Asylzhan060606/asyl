package com.example.labka.controller;

import com.example.labka.service.EmailVerificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class VerificationController {
    private final EmailVerificationService emailVerificationService;

    public VerificationController(EmailVerificationService emailVerificationService) {
        this.emailVerificationService = emailVerificationService;
    }

    @GetMapping("/verify")
    public String verifyPage(@RequestParam(value = "email", required = false) String email, Model model) {
        model.addAttribute("email", email);
        return "verify";
    }

    @PostMapping("/verify")
    public String verify(@RequestParam("email") String email,
                         @RequestParam("code") String code,
                         Model model) {
        try {
            emailVerificationService.verify(email, code);
            return "redirect:/login?verified";
        } catch (Exception ex) {
            model.addAttribute("email", email);
            model.addAttribute("error", ex.getMessage());
            return "verify";
        }
    }

    @PostMapping("/verify/resend")
    public String resend(@RequestParam("email") String email, Model model) {
        try {
            emailVerificationService.resend(email);
            model.addAttribute("email", email);
            model.addAttribute("message", "Verification code sent again");
            return "verify";
        } catch (Exception ex) {
            model.addAttribute("email", email);
            model.addAttribute("error", ex.getMessage());
            return "verify";
        }
    }
}
