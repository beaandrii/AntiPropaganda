package ua.edu.diploma.dto.response;

import ua.edu.diploma.domain.enums.QuestionType;

import java.util.List;

public record QuizResponse(
        Long id,
        String title,
        int passingScore,
        List<QuestionResponse> questions
) {
    public record QuestionResponse(
            Long id,
            String questionText,
            QuestionType questionType,
            int points,
            List<OptionResponse> options
    ) {
    }

    public record OptionResponse(
            Long id,
            String optionText
    ) {
    }
}
