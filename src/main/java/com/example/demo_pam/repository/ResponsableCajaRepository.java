package com.example.demo_pam.repository;

import com.example.demo_pam.entity.ResponsableCaja;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResponsableCajaRepository extends JpaRepository<ResponsableCaja, UUID> {

    Optional<ResponsableCaja> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    List<ResponsableCaja> findAllByOrderByCreatedAtDesc();
}
