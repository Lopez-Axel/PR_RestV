package com.example.demo_pam.controller;

import com.example.demo_pam.dto.response.CajaResponse;
import com.example.demo_pam.security.AppUserPrincipal;
import com.example.demo_pam.service.CajaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/caja")
public class CajaController {

    private final CajaService cajaService;

    public CajaController(CajaService cajaService) {
        this.cajaService = cajaService;
    }

    @PreAuthorize("hasAnyAuthority('CAJA', 'ADMIN')")
    @PostMapping("/open")
    public CajaResponse open(@AuthenticationPrincipal AppUserPrincipal principal) {
        return cajaService.open(principal.getUser());
    }

    @PreAuthorize("hasAnyAuthority('CAJA', 'ADMIN')")
    @PatchMapping("/close")
    public CajaResponse close() {
        return cajaService.close();
    }

    @GetMapping("/operativa")
    public boolean isOpen() {
        return cajaService.isOpen();
    }

    @PreAuthorize("hasAnyAuthority('CAJA', 'ADMIN')")
    @GetMapping("/current")
    public ResponseEntity<CajaResponse> current() {
        CajaResponse current = cajaService.current();
        return current == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(current);
    }

    @PreAuthorize("hasAnyAuthority('CAJA', 'ADMIN')")
    @GetMapping
    public List<CajaResponse> findAll() {
        return cajaService.findAll();
    }

    @PreAuthorize("hasAnyAuthority('CAJA', 'ADMIN')")
    @GetMapping("/{id}")
    public CajaResponse findById(@PathVariable UUID id) {
        return cajaService.findById(id);
    }
}
