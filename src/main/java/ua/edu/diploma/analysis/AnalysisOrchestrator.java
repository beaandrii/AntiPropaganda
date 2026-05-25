package ua.edu.diploma.analysis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ua.edu.diploma.config.AiProperties;
import ua.edu.diploma.domain.enums.AnalysisSource;
import ua.edu.diploma.domain.enums.RiskLevel;

@Slf4j
@Component
@RequiredArgsConstructor
public class AnalysisOrchestrator implements TextAnalyzer {

    private final AiProperties aiProperties;
    private final RuleBasedTextAnalyzer ruleBasedAnalyzer;
    private final OpenAiTextAnalyzer openAiTextAnalyzer;

    @Override
    public AnalysisResult analyze(String text) {
        String provider = aiProperties.getProvider() == null
                ? "rules"
                : aiProperties.getProvider().trim().toLowerCase();

        return switch (provider) {
            case "openai" -> analyzeOpenAiOrFallback(text);
            case "hybrid" -> analyzeHybrid(text);
            default -> ruleBasedAnalyzer.analyze(text);
        };
    }

    private AnalysisResult analyzeOpenAiOrFallback(String text) {
        if (!aiProperties.isOpenAiConfigured()) {
            log.warn("OpenAI provider selected but API key is missing — using rules");
            return ruleBasedAnalyzer.analyze(text);
        }
        try {
            return openAiTextAnalyzer.analyze(text);
        } catch (Exception e) {
            log.warn("OpenAI analysis failed, fallback to rules: {}", e.getMessage());
            return ruleBasedAnalyzer.analyze(text);
        }
    }

    private AnalysisResult analyzeHybrid(String text) {
        AnalysisResult rules = ruleBasedAnalyzer.analyze(text);
        if (!aiProperties.isOpenAiConfigured()) {
            return rules;
        }
        try {
            AnalysisResult ai = openAiTextAnalyzer.analyze(text);
            return mergeResults(rules, ai);
        } catch (Exception e) {
            log.warn("Hybrid: OpenAI failed, returning rules only: {}", e.getMessage());
            return rules;
        }
    }

    private AnalysisResult mergeResults(AnalysisResult rules, AnalysisResult ai) {
        var signals = new java.util.ArrayList<java.util.Map<String, Object>>();
        signals.addAll(rules.detectedSignals());
        ai.detectedSignals().stream()
                .filter(s -> signals.stream().noneMatch(r -> r.get("type").equals(s.get("type"))))
                .forEach(signals::add);

        int propaganda = Math.max(rules.propagandaScore().intValue(), ai.propagandaScore().intValue());
        int fake = Math.max(rules.fakeScore().intValue(), ai.fakeScore().intValue());
        var propagandaBd = java.math.BigDecimal.valueOf(Math.min(100, propaganda));
        var fakeBd = java.math.BigDecimal.valueOf(Math.min(100, fake));

        RiskLevel risk = propaganda >= 70 ? RiskLevel.HIGH
                : propaganda >= 40 ? RiskLevel.MEDIUM : RiskLevel.LOW;

        String explanation = ai.explanation() + " Додатково (евристики): "
                + rules.explanation();

        return new AnalysisResult(
                risk,
                propagandaBd,
                fakeBd,
                signals,
                explanation,
                AnalysisSource.HYBRID
        );
    }
}
