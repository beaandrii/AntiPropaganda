package ua.edu.diploma.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnalyzeTextRequest(
        @NotBlank @Size(min = 10, max = 10000) String text
) {
}
