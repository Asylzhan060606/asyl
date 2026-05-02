package com.example.labka.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        boolean guest = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_GUEST".equals(a.getAuthority()));
        boolean staff = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_STAFF".equals(a.getAuthority()));

        String portal = request.getParameter("portal");
        if ("GUEST".equalsIgnoreCase(portal) && !guest) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            response.sendRedirect("/login?roleMismatch");
            return;
        }
        if ("STAFF".equalsIgnoreCase(portal) && !staff) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            response.sendRedirect("/login?roleMismatch");
            return;
        }

        if (staff) {
            response.sendRedirect("/staff/profile");
            return;
        }
        response.sendRedirect("/guest/profile");
    }
}
