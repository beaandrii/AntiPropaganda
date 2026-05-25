package ua.edu.diploma.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.diploma.domain.enums.RiskLevel;
import ua.edu.diploma.domain.repository.QuizAttemptRepository;
import ua.edu.diploma.domain.repository.TextAnalysisRepository;
import ua.edu.diploma.dto.response.UserStatsResponse;
import ua.edu.diploma.security.SecurityUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final TextAnalysisRepository analysisRepository;
    private final QuizAttemptRepository attemptRepository;

    @Transactional(readOnly = true)
    public UserStatsResponse myStats() {
        Long userId = SecurityUtils.currentUser().getId();

        long totalAnalyses = analysisRepository.countByUserId(userId);
        long highRisk = analysisRepository.countByUserIdAndRiskLevel(userId, RiskLevel.HIGH);
        BigDecimal avgPropaganda = analysisRepository.avgPropagandaScoreByUserId(userId);
        if (avgPropaganda != null) {
            avgPropaganda = avgPropaganda.setScale(2, RoundingMode.HALF_UP);
        }

        long passedQuizzes = attemptRepository.countByUserIdAndPassedTrue(userId);
        Double avgQuizPercent = attemptRepository.avgPercentScoreByUserId(userId);

        return new UserStatsResponse(
                totalAnalyses,
                highRisk,
                avgPropaganda != null ? avgPropaganda : BigDecimal.ZERO,
                passedQuizzes,
                avgQuizPercent != null ? Math.round(avgQuizPercent * 10.0) / 10.0 : 0.0
        );
    }
}
