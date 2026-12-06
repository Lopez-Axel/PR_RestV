package com.example.demo_pam.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DatabaseResetRequest(
        @NotBlank(message = "La cadena de confirmación es obligatoria")
        String confirmation
) {
}
