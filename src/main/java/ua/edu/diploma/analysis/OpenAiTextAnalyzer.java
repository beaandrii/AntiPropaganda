package ua.edu.diploma.analysis;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ua.edu.diploma.config.AiProperties;
import ua.edu.diploma.domain.enums.AnalysisSource;
import ua.edu.diploma.domain.enums.RiskLevel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenAiTextAnalyzer {

    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;
    private final RestClient.Builder restClientBuilder;

    public AnalysisResult analyze(String text) {
        if (!aiProperties.isOpenAiConfigured()) {
            throw new IllegalStateException("OpenAI API key is not configured");
        }

        String prompt = """
                Ти експерт з медіаграмотності та протидії пропаганді. Проаналізуй текст українською.
                Поверни ТІЛЬКИ валідний JSON без markdown:
                {
                  "propagandaScore": <0-100>,
                  "fakeScore": <0-100>,
                  "riskLevel": "LOW"|"MEDIUM"|"HIGH",
                  "signals": [
                    {"type": "EMOTIONAL_APPEAL|MANIPULATION|UNVERIFIED_CLAIM|DIVISIVE_LANGUAGE|NO_SOURCE|...", "confidence": 0.0-1.0, "fragment": "цитата з тексту"}
                  ],
                  "explanation": "2-4 речення українською з конкретними порадами"
                }
                Текст для аналізу:
                ---
                %s
                ---
                """.formatted(text.length() > 4000 ? text.substring(0, 4000) : text);

        RestClient client = restClientBuilder
                .baseUrl(aiProperties.getOpenai().getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + aiProperties.getOpenai().getApiKey())
                .build();

        Map<String, Object> body = Map.of(
                "model", aiProperties.getOpenai().getModel(),
                "temperature", 0.2,
                "max_tokens", aiProperties.getOpenai().getMaxTokens(),
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", "Ти аналітик дезінформації. Відповідай лише JSON."),
                        Map.of("role", "user", "content", prompt)
                )
        );

        String responseBody = client.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(responseBody);
            String content = root.path("choices").path(0).path("message").path("content").asText();
            JsonNode json = objectMapper.readTree(content);

            RiskLevel risk = RiskLevel.valueOf(json.path("riskLevel").asText("MEDIUM"));
            BigDecimal propaganda = bd(json.path("propagandaScore").asInt(50));
            BigDecimal fake = bd(json.path("fakeScore").asInt(50));

            List<Map<String, Object>> signals = new ArrayList<>();
            if (json.path("signals").isArray()) {
                for (JsonNode s : json.path("signals")) {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("type", s.path("type").asText("UNKNOWN"));
                    map.put("confidence", s.path("confidence").asDouble(0.7));
                    if (s.hasNonNull("fragment")) {
                        map.put("fragment", s.path("fragment").asText());
                    }
                    signals.add(map);
                }
            }

            String explanation = json.path("explanation").asText(
                    "Аналіз виконано за допомогою мовної моделі.");

            return new AnalysisResult(risk, propaganda, fake, signals, explanation, AnalysisSource.AI);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse OpenAI response", e);
        }
    }

    private static BigDecimal bd(int value) {
        return BigDecimal.valueOf(Math.min(100, Math.max(0, value)))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
