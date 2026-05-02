package com.example.labka.controller;

import com.example.labka.dto.RegisterForm;
import com.example.labka.exception.ConflictException;
import com.example.labka.exception.FieldValidationException;
import com.example.labka.model.User;
import com.example.labka.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    private final RegistrationService registrationService;

    public AuthController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        RegisterForm form = new RegisterForm();
        model.addAttribute("form", form);
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            User created = registrationService.register(form);
            if (Boolean.TRUE.equals(created.getEnabled())) {
                return "redirect:/login?registered";
            }
            return "redirect:/verify?email=" + form.getEmail();
        } catch (FieldValidationException ex) {
            bindingResult.rejectValue(ex.getField(), "invalid", ex.getMessage());
            return "register";
        } catch (ConflictException ex) {
            String msg = ex.getMessage() == null ? "Already exists" : ex.getMessage();
            if (msg.toLowerCase().contains("email")) {
                bindingResult.rejectValue("email", "duplicate", msg);
            } else if (msg.toLowerCase().contains("phone")) {
                bindingResult.rejectValue("phone", "duplicate", msg);
            } else {
                bindingResult.reject("duplicate", msg);
            }
            return "register";
        }
    }
}
