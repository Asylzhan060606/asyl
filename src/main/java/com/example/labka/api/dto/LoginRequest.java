package com.example.labka.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LoginRequest {
    @NotBlank(message = "Login is required")
    @Size(max = 120, message = "Login length must be at most 120")
    private String login;

    @NotBlank(message = "Password is required")
    @Size(max = 100, message = "Password length must be at most 100")
    private String password;

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

