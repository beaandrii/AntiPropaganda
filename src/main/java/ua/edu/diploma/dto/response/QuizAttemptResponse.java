package ua.edu.diploma.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record QuizAttemptResponse(
        Long id,
        Long quizId,
        String quizTitle,
        int score,
        int maxScore,
        int percentScore,
        boolean passed,
        List<Map<String, Object>> answersJson,
        Instant startedAt,
        Instant finishedAt
) {
}
