package ua.edu.diploma.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateMaterialRequest(
        @NotBlank @Size(max = 500) String title,
        @NotBlank String content,
        @Size(max = 100) String category,
        Integer orderIndex,
        Boolean published,
        @Size(max = 2000) String imageUrl
) {
}
