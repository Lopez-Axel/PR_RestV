package com.example.demo_pam.controller;

import com.example.demo_pam.dto.request.DatabaseResetRequest;
import com.example.demo_pam.dto.response.DatabaseResetResponse;
import com.example.demo_pam.service.DatabaseResetService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class DatabaseResetController {

    private final DatabaseResetService databaseResetService;

    public DatabaseResetController(DatabaseResetService databaseResetService) {
        this.databaseResetService = databaseResetService;
    }

    // Operación destructiva: solo ADMIN puede reiniciar la base de datos
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/reset-database")
    public DatabaseResetResponse reset(@Valid @RequestBody DatabaseResetRequest request) {
        return databaseResetService.reset(request.confirmation());
    }
}
