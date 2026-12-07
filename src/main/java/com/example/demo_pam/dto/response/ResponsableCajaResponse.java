package com.example.demo_pam.dto.response;

import com.example.demo_pam.entity.ResponsableCaja;
import com.example.demo_pam.entity.User;

import java.time.Instant;
import java.util.UUID;

public record ResponsableCajaResponse(
        UUID id,
        UUID userId,
        String firstName,
        String lastName,
        String email,
        String documentType,
        String documentNumber,
        String phone,
        String address,
        String position,
        String emergencyContactName,
        String emergencyContactPhone,
        Boolean active,
        Instant createdAt
) {

    public static ResponsableCajaResponse from(ResponsableCaja responsable) {
        User user = responsable.getUser();
        return new ResponsableCajaResponse(
                responsable.getId(),
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                responsable.getDocumentType(),
                responsable.getDocumentNumber(),
                responsable.getPhone(),
                responsable.getAddress(),
                responsable.getPosition(),
                responsable.getEmergencyContactName(),
                responsable.getEmergencyContactPhone(),
                responsable.getActive(),
                responsable.getCreatedAt()
        );
    }
}
