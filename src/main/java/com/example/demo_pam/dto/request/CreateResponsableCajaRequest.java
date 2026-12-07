package com.example.demo_pam.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateResponsableCajaRequest(
        @NotNull(message = "El usuario es obligatorio")
        UUID userId,

        String documentType,

        String documentNumber,

        String phone,

        String address,

        String position,

        String emergencyContactName,

        String emergencyContactPhone
) {
}
