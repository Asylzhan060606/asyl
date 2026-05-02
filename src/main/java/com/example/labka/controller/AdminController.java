package com.example.labka.controller;

import com.example.labka.dto.AdminUserForm;
import com.example.labka.model.User;
import com.example.labka.repository.UserRepository;
import com.example.labka.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Locale;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public AdminController(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/users";
    }

    @GetMapping("/create")
    public String createFormAlias(Model model) {
        return createForm(model);
    }

    @GetMapping("/users/create")
    public String createForm(Model model) {
        AdminUserForm form = new AdminUserForm();
        form.setRole("USER");
        model.addAttribute("form", form);
        return "admin/create-user";
    }

    @PostMapping("/create")
    public String createAlias(@Valid @ModelAttribute("form") AdminUserForm form, BindingResult bindingResult) {
        return create(form, bindingResult);
    }

    @PostMapping("/users/create")
    public String create(@Valid @ModelAttribute("form") AdminUserForm form, BindingResult bindingResult) {
        validateForm(form, bindingResult, null, true);
        if (bindingResult.hasErrors()) {
            return "admin/create-user";
        }

        User user = new User();
        applyForm(user, form, true);
        userRepository.save(user);
        return "redirect:/admin/users";
    }

    @GetMapping("/edit/{id}")
    public String editFormAlias(@PathVariable Long id, Model model) {
        return editForm(id, model);
    }

    @GetMapping("/users/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return "redirect:/admin/users";
        }
        AdminUserForm form = new AdminUserForm();
        form.setId(user.getId());
        form.setFullName(user.getFullName());
        form.setEmail(user.getEmail());
        form.setPhone(user.getPhone());
        form.setRole(user.getRole());
        model.addAttribute("form", form);
        return "admin/edit-user";
    }

    @PostMapping("/edit/{id}")
    public String editAlias(@PathVariable Long id,
                            @Valid @ModelAttribute("form") AdminUserForm form,
                            BindingResult bindingResult) {
        return edit(id, form, bindingResult);
    }

    @PostMapping("/users/edit/{id}")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("form") AdminUserForm form,
                       BindingResult bindingResult) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return "redirect:/admin/users";
        }

        validateForm(form, bindingResult, user, false);
        if (bindingResult.hasErrors()) {
            return "admin/edit-user";
        }

        applyForm(user, form, false);
        userRepository.save(user);
        return "redirect:/admin/users";
    }

    @GetMapping("/delete/{id}")
    public String deleteLegacy(@PathVariable Long id) {
        userRepository.deleteById(id);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/delete/{id}")
    public String delete(@PathVariable Long id) {
        userRepository.deleteById(id);
        return "redirect:/admin/users";
    }

    private void validateForm(AdminUserForm form, BindingResult bindingResult, User existing, boolean requirePassword) {
        String email = normalizeEmail(form.getEmail());
        String phone = normalizePhone(form.getPhone());
        form.setEmail(email);
        form.setPhone(phone);

        if ((email == null || email.isBlank()) && (phone == null || phone.isBlank())) {
            bindingResult.addError(new FieldError("form", "email", "Email or phone is required"));
            bindingResult.addError(new FieldError("form", "phone", "Email or phone is required"));
        }

        if (email != null && !email.isBlank() && !isValidEmail(email)) {
            bindingResult.addError(new FieldError("form", "email", "Email is invalid"));
        }
        if (phone != null && !phone.isBlank() && !isValidPhone(phone)) {
            bindingResult.addError(new FieldError("form", "phone", "Phone is invalid"));
        }

        if (email != null && !email.isBlank()) {
            userRepository.findByEmailIgnoreCase(email).ifPresent(found -> {
                if (existing == null || !found.getId().equals(existing.getId())) {
                    bindingResult.addError(new FieldError("form", "email", "Email already exists"));
                }
            });
        }
        if (phone != null && !phone.isBlank()) {
            userRepository.findByPhone(phone).ifPresent(found -> {
                if (existing == null || !found.getId().equals(existing.getId())) {
                    bindingResult.addError(new FieldError("form", "phone", "Phone already exists"));
                }
            });
        }

        if (requirePassword) {
            if (form.getPassword() == null || form.getPassword().isBlank()) {
                bindingResult.addError(new FieldError("form", "password", "Password required"));
            } else if (form.getPassword().length() < 6) {
                bindingResult.addError(new FieldError("form", "password", "Password length must be at least 6"));
            }
        } else if (form.getPassword() != null && !form.getPassword().isBlank() && form.getPassword().length() < 6) {
            bindingResult.addError(new FieldError("form", "password", "Password length must be at least 6"));
        }

        String role = normalizeRole(form.getRole());
        if (role == null) {
            bindingResult.addError(new FieldError("form", "role", "Role must be USER or ADMIN"));
        } else {
            form.setRole(role);
        }
    }

    private void applyForm(User user, AdminUserForm form, boolean requirePassword) {
        String loginIdentifier = form.getEmail() != null && !form.getEmail().isBlank()
                ? form.getEmail()
                : form.getPhone();
        boolean passwordChanged = !requirePassword && form.getPassword() != null && !form.getPassword().isBlank();
        user.setUsername(loginIdentifier);
        user.setFullName(form.getFullName() == null ? "" : form.getFullName().trim());
        user.setEmail(form.getEmail());
        user.setPhone(form.getPhone());
        user.setRole(form.getRole());
        if (requirePassword || passwordChanged) {
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        }
        if (passwordChanged) {
            emailService.sendPasswordChangedEmail(user);
        }
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        String trimmed = email.trim();
        return trimmed.isEmpty() ? null : trimmed.toLowerCase();
    }

    private String normalizePhone(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (char ch : trimmed.toCharArray()) {
            if (Character.isDigit(ch)) {
                builder.append(ch);
            }
        }
        return builder.length() == 0 ? null : builder.toString();
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    private boolean isValidPhone(String phone) {
        int digits = 0;
        for (char ch : phone.toCharArray()) {
            if (Character.isDigit(ch)) {
                digits++;
            }
        }
        return digits >= 7;
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return null;
        }
        String normalized = role.trim().toUpperCase(Locale.ROOT);
        if (!normalized.equals("USER") && !normalized.equals("ADMIN")) {
            return null;
        }
        return normalized;
    }
}
