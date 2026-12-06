package com.example.demo_pam.service;

import com.example.demo_pam.dto.response.DatabaseResetResponse;
import com.example.demo_pam.exception.BusinessRuleViolationException;
import jakarta.persistence.EntityManagerFactory;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class DatabaseResetService {

    private static final String RESET_CONFIRMATION = "tetra-end-test";

    private final Flyway flyway;
    private final EntityManagerFactory entityManagerFactory;
    private final ReentrantLock resetLock = new ReentrantLock();

    public DatabaseResetService(Flyway flyway, EntityManagerFactory entityManagerFactory) {
        this.flyway = flyway;
        this.entityManagerFactory = entityManagerFactory;
    }

    public DatabaseResetResponse reset(String confirmation) {
        if (!RESET_CONFIRMATION.equals(confirmation)) {
            throw new IllegalArgumentException("La cadena de confirmación es inválida");
        }
        if (!resetLock.tryLock()) {
            throw new BusinessRuleViolationException("Ya hay un reinicio de base de datos en curso");
        }
        try {
            Flyway resetFlyway = Flyway.configure()
                    .configuration(flyway.getConfiguration())
                    .cleanDisabled(false)
                    .baselineOnMigrate(true)
                    .baselineVersion("0")
                    .load();
            resetFlyway.clean();
            entityManagerFactory.unwrap(SessionFactory.class).getSchemaManager().create(false);
            MigrateResult result = resetFlyway.migrate();
            return new DatabaseResetResponse(
                    "Base de datos reiniciada y migraciones aplicadas",
                    result.migrationsExecuted,
                    result.targetSchemaVersion,
                    Instant.now());
        } finally {
            resetLock.unlock();
        }
    }
}
