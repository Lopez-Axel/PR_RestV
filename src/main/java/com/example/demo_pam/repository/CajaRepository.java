package com.example.demo_pam.repository;

import com.example.demo_pam.entity.Caja;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CajaRepository extends JpaRepository<Caja, UUID> {

    Optional<Caja> findFirstByOpenMarkerTrue();

    boolean existsByOpenMarkerTrue();

    // Comparte el bloqueo durante la operación para que el cierre espere a que termine.
    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<Caja> findByOpenMarkerTrue();

    // Bloquea el turno abierto para que el cierre calcule el monto y no se cruce con otro cierre
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Caja> findFirstByOpenMarkerTrueOrderByOpenedAtDesc();

    List<Caja> findAllByOrderByOpenedAtDesc();
}
