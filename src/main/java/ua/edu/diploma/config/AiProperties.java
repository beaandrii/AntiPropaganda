package ua.edu.diploma.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.ai")
public class AiProperties {

    /** rules | openai | hybrid */
    private String provider = "rules";

    private OpenAi openai = new OpenAi();

    @Getter
    @Setter
    public static class OpenAi {
        private String apiKey = "";
        private String model = "gpt-4o-mini";
        private String baseUrl = "https://api.openai.com/v1";
        private int maxTokens = 800;
    }

    public boolean isOpenAiConfigured() {
        return openai.getApiKey() != null && !openai.getApiKey().isBlank();
    }
}
