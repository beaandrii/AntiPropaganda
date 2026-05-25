package ua.edu.diploma.dto.response;

import ua.edu.diploma.domain.enums.AnalysisSource;
import ua.edu.diploma.domain.enums.RiskLevel;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record AnalysisResponse(
        Long id,
        String inputText,
        RiskLevel riskLevel,
        BigDecimal propagandaScore,
        BigDecimal fakeScore,
        List<Map<String, Object>> detectedSignals,
        String explanation,
        AnalysisSource source,
        Instant createdAt
) {
}
