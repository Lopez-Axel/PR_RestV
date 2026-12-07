package com.example.demo_pam.service;

import com.example.demo_pam.dto.request.CreateResponsableCajaRequest;
import com.example.demo_pam.dto.request.UpdateResponsableCajaRequest;
import com.example.demo_pam.dto.response.ResponsableCajaResponse;
import com.example.demo_pam.entity.ResponsableCaja;
import com.example.demo_pam.entity.User;
import com.example.demo_pam.exception.ConflictException;
import com.example.demo_pam.exception.ResourceNotFoundException;
import com.example.demo_pam.repository.ResponsableCajaRepository;
import com.example.demo_pam.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ResponsableCajaService {

    private final ResponsableCajaRepository responsableCajaRepository;
    private final UserRepository userRepository;

    public ResponsableCajaService(ResponsableCajaRepository responsableCajaRepository,
                                  UserRepository userRepository) {
        this.responsableCajaRepository = responsableCajaRepository;
        this.userRepository = userRepository;
    }

    // Transacción atómica: valida el usuario y crea su perfil de responsable
    @Transactional
    public ResponsableCajaResponse create(CreateResponsableCajaRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + request.userId()));
        if (responsableCajaRepository.existsByUserId(user.getId())) {
            throw new ConflictException("El usuario ya tiene un perfil de responsable de caja");
        }
        ResponsableCaja responsable = new ResponsableCaja();
        responsable.setUser(user);
        responsable.setDocumentType(request.documentType());
        responsable.setDocumentNumber(request.documentNumber());
        responsable.setPhone(request.phone());
        responsable.setAddress(request.address());
        responsable.setPosition(request.position());
        responsable.setEmergencyContactName(request.emergencyContactName());
        responsable.setEmergencyContactPhone(request.emergencyContactPhone());
        return ResponsableCajaResponse.from(responsableCajaRepository.save(responsable));
    }

    // Transacción de escritura: aplica solo los campos enviados y persiste el perfil
    @Transactional
    public ResponsableCajaResponse update(UUID id, UpdateResponsableCajaRequest request) {
        ResponsableCaja responsable = getResponsable(id);
        if (request.documentType() != null) {
            responsable.setDocumentType(request.documentType());
        }
        if (request.documentNumber() != null) {
            responsable.setDocumentNumber(request.documentNumber());
        }
        if (request.phone() != null) {
            responsable.setPhone(request.phone());
        }
        if (request.address() != null) {
            responsable.setAddress(request.address());
        }
        if (request.position() != null) {
            responsable.setPosition(request.position());
        }
        if (request.emergencyContactName() != null) {
            responsable.setEmergencyContactName(request.emergencyContactName());
        }
        if (request.emergencyContactPhone() != null) {
            responsable.setEmergencyContactPhone(request.emergencyContactPhone());
        }
        if (request.active() != null) {
            responsable.setActive(request.active());
        }
        return ResponsableCajaResponse.from(responsableCajaRepository.save(responsable));
    }

    // Transacción de solo lectura: el mapeo a DTO toca la asociación lazy con User
    @Transactional(readOnly = true)
    public List<ResponsableCajaResponse> findAll() {
        return responsableCajaRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(ResponsableCajaResponse::from)
                .toList();
    }

    // Transacción de solo lectura: el mapeo a DTO toca la asociación lazy con User
    @Transactional(readOnly = true)
    public ResponsableCajaResponse findById(UUID id) {
        return ResponsableCajaResponse.from(getResponsable(id));
    }

    // Transacción de solo lectura: el mapeo a DTO toca la asociación lazy con User
    @Transactional(readOnly = true)
    public ResponsableCajaResponse findByUserId(UUID userId) {
        return responsableCajaRepository.findByUserId(userId)
                .map(ResponsableCajaResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El usuario no tiene un perfil de responsable de caja: " + userId));
    }

    private ResponsableCaja getResponsable(UUID id) {
        return responsableCajaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Responsable de caja no encontrado: " + id));
    }
}
