package ua.edu.diploma.dto.response;

import ua.edu.diploma.domain.enums.UserRole;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        UserRole role,
        Instant createdAt
) {
}
