package ua.edu.diploma.dto.response;

public record MaterialSummaryResponse(
        Long id,
        String title,
        String category,
        int orderIndex,
        String imageUrl
) {
}
