package com.example.labka.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "app_users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String username;

    @Column(length = 120)
    private String fullName;

    @Column(unique = true, length = 120)
    private String email;

    @Column(unique = true, length = 40)
    private String phone;

    @Column(length = 500)
    private String avatarUrl;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 20)
    private String role;

    @Column
    private Boolean enabled;

    @Column(length = 12)
    private String verificationCode;

    @Column
    private Instant verificationExpiresAt;

    @Column(length = 255)
    private String pendingPassword;

    @Column(length = 12)
    private String passwordChangeCode;

    @Column
    private Instant passwordChangeExpiresAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public String getVerificationCode() {
        return verificationCode;
    }

    public void setVerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }

    public Instant getVerificationExpiresAt() {
        return verificationExpiresAt;
    }

    public void setVerificationExpiresAt(Instant verificationExpiresAt) {
        this.verificationExpiresAt = verificationExpiresAt;
    }

    public String getPendingPassword() {
        return pendingPassword;
    }

    public void setPendingPassword(String pendingPassword) {
        this.pendingPassword = pendingPassword;
    }

    public String getPasswordChangeCode() {
        return passwordChangeCode;
    }

    public void setPasswordChangeCode(String passwordChangeCode) {
        this.passwordChangeCode = passwordChangeCode;
    }

    public Instant getPasswordChangeExpiresAt() {
        return passwordChangeExpiresAt;
    }

    public void setPasswordChangeExpiresAt(Instant passwordChangeExpiresAt) {
        this.passwordChangeExpiresAt = passwordChangeExpiresAt;
    }
}
