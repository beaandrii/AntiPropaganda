package ua.edu.diploma.dto.response;

import java.time.Instant;

public record MaterialResponse(
        Long id,
        String title,
        String content,
        String category,
        int orderIndex,
        String imageUrl,
        Instant createdAt
) {
}
