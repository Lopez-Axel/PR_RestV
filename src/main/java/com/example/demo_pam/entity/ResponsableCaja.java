package com.example.demo_pam.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "responsable_caja", uniqueConstraints = {
        // Un usuario de caja tiene como máximo un perfil de responsable
        @UniqueConstraint(name = "uk_responsable_caja_user", columnNames = "user_id")
})
@Getter
@Setter
public class ResponsableCaja extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String documentType;

    private String documentNumber;

    private String phone;

    private String address;

    private String position;

    @Column(name = "emergency_contact_name")
    private String emergencyContactName;

    @Column(name = "emergency_contact_phone")
    private String emergencyContactPhone;

    @Column(nullable = false)
    private Boolean active = true;
}
