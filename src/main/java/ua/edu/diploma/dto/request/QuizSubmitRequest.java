package ua.edu.diploma.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record QuizSubmitRequest(
        @NotEmpty List<@Valid AnswerItem> answers
) {
    public record AnswerItem(
            @NotNull Long questionId,
            @NotEmpty List<Long> selectedOptionIds
    ) {
    }
}
