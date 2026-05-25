package ua.edu.diploma.dto.response;

public record AuthResponse(
        String token,
        UserResponse user
) {
}
