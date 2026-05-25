package ua.edu.diploma.dto.response;

import java.math.BigDecimal;

public record UserStatsResponse(
        long totalAnalyses,
        long highRiskAnalyses,
        BigDecimal avgPropagandaScore,
        long passedQuizzes,
        Double avgQuizPercent
) {
}
