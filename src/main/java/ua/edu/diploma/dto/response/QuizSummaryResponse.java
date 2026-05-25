package ua.edu.diploma.dto.response;

public record QuizSummaryResponse(
        Long id,
        String title,
        int passingScore
) {
}
