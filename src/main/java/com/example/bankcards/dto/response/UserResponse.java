package com.example.bankcards.dto.response;

import com.example.bankcards.entity.UserRole;
import java.time.LocalDateTime;
import java.util.Set;

public record UserResponse(
    Long id,
    String username,
    String fullName,
    Set<UserRole> roles,
    boolean enabled,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
