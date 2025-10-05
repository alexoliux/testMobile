package com.example.bankcards.dto.request;

import com.example.bankcards.entity.UserRole;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record UpdateUserRequest(
    @Nullable @Size(min = 8, max = 128) String password,
    @Nullable @Size(max = 128) String fullName,
    @Nullable Set<UserRole> roles,
    @Nullable Boolean enabled
) {
}
