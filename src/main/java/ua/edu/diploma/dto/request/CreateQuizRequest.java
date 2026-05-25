package ua.edu.diploma.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import ua.edu.diploma.domain.enums.QuestionType;

import java.util.List;

public record CreateQuizRequest(
        @NotBlank @Size(max = 500) String title,
        @Min(0) @Max(100) Integer passingScore,
        Boolean published,
        @NotEmpty @Valid List<CreateQuestionRequest> questions
) {
    public record CreateQuestionRequest(
            @NotBlank String questionText,
            QuestionType questionType,
            @Min(1) Integer points,
            Integer orderIndex,
            @NotEmpty @Valid List<CreateOptionRequest> options
    ) {
    }

    public record CreateOptionRequest(
            @NotBlank String optionText,
            @NotNull Boolean correct,
            Integer orderIndex
    ) {
    }
}
