package com.example.demo_pam.controller;

import com.example.demo_pam.dto.response.UserDirectoryResponse;
import com.example.demo_pam.security.AppUserPrincipal;
import com.example.demo_pam.security.JwtService;
import com.example.demo_pam.service.UserPresenceService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserPresenceController {

    private final UserPresenceService presenceService;
    private final JwtService jwtService;

    public UserPresenceController(UserPresenceService presenceService, JwtService jwtService) {
        this.presenceService = presenceService;
        this.jwtService = jwtService;
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/directory")
    public List<UserDirectoryResponse> directory() {
        return presenceService.directory();
    }

    @PostMapping("/me/presence")
    // Spring devuelve 204 porque registrar actividad no devuelve datos.
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recordActivity(@AuthenticationPrincipal AppUserPrincipal principal, HttpServletRequest request) {
        String token = request.getHeader(HttpHeaders.AUTHORIZATION).substring("Bearer ".length());
        presenceService.recordActivity(principal.getUser().getId(), jwtService.extractSessionStartedAt(token));
    }
}
