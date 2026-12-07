package com.example.demo_pam.dto.response;

import com.example.demo_pam.entity.Caja;
import com.example.demo_pam.entity.ResponsableCaja;
import com.example.demo_pam.entity.User;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CajaResponse(
        UUID id,
        UUID responsableId,
        String responsableName,
        String responsableDocument,
        String status,
        Instant openedAt,
        Instant closedAt,
        BigDecimal monto,
        Instant createdAt
) {

    public static CajaResponse from(Caja caja, BigDecimal monto) {
        ResponsableCaja responsable = caja.getResponsable();
        User user = responsable.getUser();
        String name = ((user.getFirstName() == null ? "" : user.getFirstName()) + " "
                + (user.getLastName() == null ? "" : user.getLastName())).trim();
        return new CajaResponse(
                caja.getId(),
                responsable.getId(),
                name,
                responsable.getDocumentNumber(),
                caja.getClosedAt() == null ? "ABIERTA" : "CERRADA",
                caja.getOpenedAt(),
                caja.getClosedAt(),
                monto,
                caja.getCreatedAt()
        );
    }
}
