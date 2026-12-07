package com.example.demo_pam.service;

import com.example.demo_pam.dto.response.CajaResponse;
import com.example.demo_pam.entity.Caja;
import com.example.demo_pam.entity.PaymentStatus;
import com.example.demo_pam.entity.ResponsableCaja;
import com.example.demo_pam.entity.User;
import com.example.demo_pam.exception.BusinessRuleViolationException;
import com.example.demo_pam.exception.ConflictException;
import com.example.demo_pam.exception.ResourceNotFoundException;
import com.example.demo_pam.repository.CajaRepository;
import com.example.demo_pam.repository.PaymentRepository;
import com.example.demo_pam.repository.ResponsableCajaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CajaService {

    private final CajaRepository cajaRepository;
    private final ResponsableCajaRepository responsableCajaRepository;
    private final PaymentRepository paymentRepository;

    public CajaService(CajaRepository cajaRepository,
                       ResponsableCajaRepository responsableCajaRepository,
                       PaymentRepository paymentRepository) {
        this.cajaRepository = cajaRepository;
        this.responsableCajaRepository = responsableCajaRepository;
        this.paymentRepository = paymentRepository;
    }

    // Transacción atómica: valida que no haya turno abierto y crea el nuevo turno
    @Transactional
    public CajaResponse open(User user) {
        if (cajaRepository.existsByOpenMarkerTrue()) {
            throw new ConflictException("Ya hay una caja abierta; cerrala antes de abrir un nuevo turno");
        }
        ResponsableCaja responsable = responsableCajaRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BusinessRuleViolationException(
                        "El usuario no tiene un perfil de responsable de caja"));
        if (!Boolean.TRUE.equals(responsable.getActive())) {
            throw new BusinessRuleViolationException("El responsable de caja está inactivo");
        }
        Caja caja = new Caja();
        caja.setResponsable(responsable);
        caja.setOpenedAt(Instant.now());
        caja.setOpenMarker(Boolean.TRUE);
        return CajaResponse.from(cajaRepository.save(caja), BigDecimal.ZERO);
    }

    // Transacción atómica: bloquea el turno abierto, calcula el monto y lo cierra
    @Transactional
    public CajaResponse close() {
        Caja caja = cajaRepository.findFirstByOpenMarkerTrueOrderByOpenedAtDesc()
                .orElseThrow(() -> new BusinessRuleViolationException("No hay una caja abierta"));
        Instant now = Instant.now();
        BigDecimal monto = calcularMonto(caja.getOpenedAt(), now);
        caja.setClosedAt(now);
        caja.setMonto(monto);
        caja.setOpenMarker(null);
        return CajaResponse.from(cajaRepository.save(caja), monto);
    }

    // Transacción de solo lectura: el monto parcial y el DTO tocan asociaciones lazy
    @Transactional(readOnly = true)
    public CajaResponse current() {
        return cajaRepository.findFirstByOpenMarkerTrue()
                .map(caja -> CajaResponse.from(caja, calcularMonto(caja.getOpenedAt(), Instant.now())))
                .orElse(null);
    }

    // Transacción de solo lectura: el DTO toca la asociación lazy con ResponsableCaja y User
    @Transactional(readOnly = true)
    public List<CajaResponse> findAll() {
        return cajaRepository.findAllByOrderByOpenedAtDesc().stream()
                .map(caja -> CajaResponse.from(caja, caja.getMonto() != null
                        ? caja.getMonto()
                        : calcularMonto(caja.getOpenedAt(),
                                caja.getClosedAt() != null ? caja.getClosedAt() : Instant.now())))
                .toList();
    }

    // Transacción de solo lectura: el DTO toca asociaciones lazy
    @Transactional(readOnly = true)
    public CajaResponse findById(UUID id) {
        Caja caja = cajaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turno de caja no encontrado: " + id));
        BigDecimal monto = caja.getMonto() != null
                ? caja.getMonto()
                : calcularMonto(caja.getOpenedAt(),
                        caja.getClosedAt() != null ? caja.getClosedAt() : Instant.now());
        return CajaResponse.from(caja, monto);
    }

    public boolean isOpen() {
        return cajaRepository.existsByOpenMarkerTrue();
    }

    // Mantiene el bloqueo del turno en la transacción de la operación hasta su confirmación.
    @Transactional(propagation = Propagation.MANDATORY)
    public void requireOpenForOperation() {
        cajaRepository.findByOpenMarkerTrue().orElseThrow(() ->
                new ConflictException("La caja está cerrada. Abre un turno de caja para continuar."));
    }

    private BigDecimal calcularMonto(Instant from, Instant to) {
        return paymentRepository.sumAmountByPaymentStatusNameAndPaymentDateBetween(
                PaymentStatus.PaymentStatusName.CONFIRMED, from, to);
    }
}
