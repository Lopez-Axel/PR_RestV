package com.example.demo_pam.dto.request;

import com.example.demo_pam.entity.User;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(
        @NotNull(message = "El rol es obligatorio")
        User.Role role
) {
}
