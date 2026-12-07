package com.example.demo_pam.controller;

import com.example.demo_pam.dto.request.CreateResponsableCajaRequest;
import com.example.demo_pam.dto.request.UpdateResponsableCajaRequest;
import com.example.demo_pam.dto.response.ResponsableCajaResponse;
import com.example.demo_pam.security.AppUserPrincipal;
import com.example.demo_pam.service.ResponsableCajaService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/responsables-caja")
public class ResponsableCajaController {

    private final ResponsableCajaService responsableCajaService;

    public ResponsableCajaController(ResponsableCajaService responsableCajaService) {
        this.responsableCajaService = responsableCajaService;
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    public ResponsableCajaResponse create(
            // Dispara la validación de las restricciones del DTO antes de ejecutar el método
            @Valid @RequestBody CreateResponsableCajaRequest request) {
        return responsableCajaService.create(request);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'CAJA')")
    @GetMapping
    public List<ResponsableCajaResponse> findAll() {
        return responsableCajaService.findAll();
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'CAJA')")
    @GetMapping("/me")
    public ResponsableCajaResponse me(@AuthenticationPrincipal AppUserPrincipal principal) {
        return responsableCajaService.findByUserId(principal.getUser().getId());
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'CAJA')")
    @GetMapping("/{id}")
    public ResponsableCajaResponse findById(@PathVariable UUID id) {
        return responsableCajaService.findById(id);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponsableCajaResponse update(@PathVariable UUID id,
            // Dispara la validación de las restricciones del DTO antes de ejecutar el método
            @Valid @RequestBody UpdateResponsableCajaRequest request) {
        return responsableCajaService.update(id, request);
    }
}
