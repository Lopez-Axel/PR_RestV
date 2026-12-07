package com.example.demo_pam.dto.response;

import java.time.Instant;

public record UserDirectoryResponse(UserResponse user, boolean online, Instant sessionStartedAt) {
}
