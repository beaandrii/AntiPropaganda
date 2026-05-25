package ua.edu.diploma.analysis;

import ua.edu.diploma.domain.enums.AnalysisSource;
import ua.edu.diploma.domain.enums.RiskLevel;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record AnalysisResult(
        RiskLevel riskLevel,
        BigDecimal propagandaScore,
        BigDecimal fakeScore,
        List<Map<String, Object>> detectedSignals,
        String explanation,
        AnalysisSource source
) {
}
