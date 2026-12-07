package com.example.demo_pam.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "caja")
@Getter
@Setter
public class Caja extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_caja_id", nullable = false)
    private ResponsableCaja responsable;

    @Column(name = "opened_at", nullable = false)
    private Instant openedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(precision = 12, scale = 2)
    private BigDecimal monto;

    // Único en true solo mientras el turno está abierto; en null permite múltiples turnos cerrados
    @Column(name = "open_marker", unique = true)
    private Boolean openMarker;
}
