package com.example.demo_pam.config;

import com.example.demo_pam.entity.ResponsableCaja;
import com.example.demo_pam.repository.ResponsableCajaRepository;
import com.example.demo_pam.repository.UserRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ResponsableCajaSeeder {

    private final UserRepository userRepository;
    private final ResponsableCajaRepository responsableCajaRepository;

    public ResponsableCajaSeeder(UserRepository userRepository,
                                 ResponsableCajaRepository responsableCajaRepository) {
        this.userRepository = userRepository;
        this.responsableCajaRepository = responsableCajaRepository;
    }

    // Carga los responsables iniciales cuando Hibernate ya creó su tabla.
    @EventListener(ApplicationReadyEvent.class)
    // Guarda las dos asignaciones iniciales en una sola transacción.
    @Transactional
    public void seedDefaults() {
        seed("sofia.ramirez@tetra.com", "DNI", "30111222", "+54 11 5555-1001",
                "Av. Siempre Viva 742", "Cajera", "Marta Ramirez", "+54 11 5555-2001");
        seed("diego.herrera@tetra.com", "DNI", "28999888", "+54 11 5555-1002",
                "Calle Falsa 123", "Cajero", "Raul Herrera", "+54 11 5555-2002");
    }

    private void seed(String email, String documentType, String documentNumber, String phone,
                      String address, String position, String emergencyContactName,
                      String emergencyContactPhone) {
        userRepository.findByEmail(email).ifPresent(user -> {
            if (responsableCajaRepository.existsByUserId(user.getId())) {
                return;
            }
            ResponsableCaja responsable = new ResponsableCaja();
            responsable.setUser(user);
            responsable.setDocumentType(documentType);
            responsable.setDocumentNumber(documentNumber);
            responsable.setPhone(phone);
            responsable.setAddress(address);
            responsable.setPosition(position);
            responsable.setEmergencyContactName(emergencyContactName);
            responsable.setEmergencyContactPhone(emergencyContactPhone);
            responsableCajaRepository.save(responsable);
        });
    }
}
