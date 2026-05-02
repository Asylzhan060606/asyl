package com.example.labka.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AdminUserForm {
    private Long id;

    @NotBlank(message = "Full name required")
    @Size(max = 120, message = "Full name length must be at most 120")
    private String fullName;

    @Size(max = 120, message = "Email length must be at most 120")
    private String email;

    @Size(max = 40, message = "Phone length must be at most 40")
    private String phone;

    @NotBlank(message = "Role required")
    private String role;

    private String password;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
