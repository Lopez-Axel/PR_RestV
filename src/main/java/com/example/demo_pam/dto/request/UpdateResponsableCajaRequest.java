package com.example.demo_pam.dto.request;

public record UpdateResponsableCajaRequest(
        String documentType,

        String documentNumber,

        String phone,

        String address,

        String position,

        String emergencyContactName,

        String emergencyContactPhone,

        Boolean active
) {
}
