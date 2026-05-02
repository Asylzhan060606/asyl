package com.example.labka.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterForm {
    @NotBlank(message = "Full name required")
    @Size(max = 120, message = "Full name length must be at most 120")
    private String fullName;

    @Size(max = 120, message = "Email length must be at most 120")
    private String email;

    @Size(max = 40, message = "Phone length must be at most 40")
    private String phone;

    @NotBlank(message = "Password required")
    @Size(min = 6, max = 100, message = "Password length must be at least 6")
    private String password;

    @NotBlank(message = "Confirm password required")
    private String confirmPassword;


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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

}
