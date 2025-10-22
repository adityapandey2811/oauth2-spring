package com.example.resourceserver.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Slf4j
public class TestController {

    @GetMapping("/public/hello")
    public Map<String, String> publicEndpoint() {
        return Map.of(
                "message", "This is a public endpoint - no authentication required",
                "timestamp", String.valueOf(System.currentTimeMillis())
        );
    }

    @GetMapping("/user/profile")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Map<String, Object> userProfile(Authentication authentication) {
        return getUserInfo(authentication, "User Profile");
    }

    @GetMapping("/user/dashboard")
    @PreAuthorize("hasAuthority('SCOPE_read')")
    public Map<String, Object> userDashboard(Authentication authentication) {
        return getUserInfo(authentication, "User Dashboard - Read Scope Required");
    }

    @GetMapping("/admin/panel")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> adminPanel(Authentication authentication) {
        return getUserInfo(authentication, "Admin Panel");
    }

    @GetMapping("/protected/test")
    public Map<String, Object> protectedEndpoint(Authentication authentication) {
        return getUserInfo(authentication, "Protected Test Endpoint");
    }

    private Map<String, Object> getUserInfo(Authentication authentication, String endpoint) {
        Map<String, Object> response = new HashMap<>();
        response.put("endpoint", endpoint);
        response.put("username", authentication.getName());
        response.put("authorities", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));

        // Extract JWT claims if available
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            response.put("subject", jwt.getSubject());
            response.put("scopes", jwt.getClaimAsStringList("scope"));
            response.put("issuedAt", jwt.getIssuedAt());
            response.put("expiresAt", jwt.getExpiresAt());
        }

        response.put("timestamp", System.currentTimeMillis());

        log.info("Access granted to {} for user: {}", endpoint, authentication.getName());

        return response;
    }
}