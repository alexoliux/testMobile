package com.example.bankcards.dto.request;

import com.example.bankcards.entity.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record CreateUserRequest(
    @NotBlank @Size(min = 3, max = 64) String username,
    @NotBlank @Size(min = 8, max = 128) String password,
    @NotBlank @Size(max = 128) String fullName,
    @NotEmpty Set<UserRole> roles,
    boolean enabled
) {
}
