package com.example.demo_pam.dto.response;

import java.time.Instant;

public record DatabaseResetResponse(
        String message,
        int migrationsExecuted,
        String schemaVersion,
        Instant resetAt
) {
}
