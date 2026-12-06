package com.example.demo_pam.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record OrderDetailUpdateRequest(
        // El identificador del plato no puede omitirse
        @NotNull(message = "El plato es obligatorio")
        UUID dishId,

        // La cantidad debe estar presente
        @NotNull(message = "La cantidad es obligatoria")
        // La cantidad debe ser positiva
        @Positive(message = "La cantidad debe ser mayor a cero")
        Long quantity
) {
}
