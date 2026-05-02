package com.example.labka.api;

import com.example.labka.api.dto.LoginRequest;
import com.example.labka.api.dto.RegisterRequest;
import com.example.labka.api.dto.ResendVerificationRequest;
import com.example.labka.api.dto.UserResponse;
import com.example.labka.api.dto.VerifyEmailRequest;
import com.example.labka.exception.BadRequestException;
import com.example.labka.exception.UnauthorizedException;
import com.example.labka.model.User;
import com.example.labka.service.EmailVerificationService;
import com.example.labka.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final EmailVerificationService emailVerificationService;

    public AuthApiController(UserService userService,
                             AuthenticationManager authenticationManager,
                             EmailVerificationService emailVerificationService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.emailVerificationService = emailVerificationService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new BadRequestException("Email is required");
        }
        User created = userService.register(request);
        boolean verificationRequired = !Boolean.TRUE.equals(created.getEnabled());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", verificationRequired ? "Verification code sent to email" : "Registration completed",
                "verificationRequired", verificationRequired,
                "user", UserResponse.fromEntity(created)
        ));
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@Valid @RequestBody VerifyEmailRequest request) {
        User verified = emailVerificationService.verify(request.getEmail(), request.getCode());
        return ResponseEntity.ok(Map.of(
                "message", "Account verified",
                "user", UserResponse.fromEntity(verified)
        ));
    }

    @PostMapping("/resend-code")
    public ResponseEntity<?> resend(@Valid @RequestBody ResendVerificationRequest request) {
        emailVerificationService.resend(request.getEmail());
        return ResponseEntity.ok(Map.of(
                "message", "Verification code sent to email"
        ));
    }

    /**
     * MVP login:
     * - validates credentials
     * - creates session (JSESSIONID) so next calls can reuse it (Postman can keep cookies)
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getLogin(), request.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            httpRequest.getSession(true);

            return ResponseEntity.ok(Map.of(
                    "message", "OK",
                    "user", userService.findByUsername(authentication.getName()).map(UserResponse::fromEntity).orElse(null)
            ));
        } catch (DisabledException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "message", "Account is not verified. Please check your email for the code.",
                    "verificationRequired", true
            ));
        } catch (BadCredentialsException ex) {
            throw new UnauthorizedException("Invalid login or password");
        }
    }
}
