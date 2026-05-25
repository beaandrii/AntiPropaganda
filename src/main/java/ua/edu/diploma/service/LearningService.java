package ua.edu.diploma.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.diploma.domain.entity.LearningMaterial;
import org.springframework.web.multipart.MultipartFile;
import ua.edu.diploma.domain.repository.LearningMaterialRepository;
import ua.edu.diploma.dto.request.CreateMaterialRequest;
import ua.edu.diploma.dto.response.MaterialResponse;
import ua.edu.diploma.dto.response.MaterialSummaryResponse;
import ua.edu.diploma.exception.ApiException;
import ua.edu.diploma.mapper.AppMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LearningService {

    private final LearningMaterialRepository materialRepository;
    private final MaterialImageStorageService imageStorageService;
    private final AppMapper mapper;

    @Transactional(readOnly = true)
    public List<MaterialSummaryResponse> listPublished() {
        return materialRepository.findByPublishedTrueOrderByOrderIndexAsc().stream()
                .map(mapper::toMaterialSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public MaterialResponse getPublished(Long id) {
        LearningMaterial material = materialRepository.findByIdAndPublishedTrue(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Material not found"));
        return mapper.toMaterialResponse(material);
    }

    @Transactional
    public MaterialResponse create(CreateMaterialRequest request) {
        return create(request, null);
    }

    @Transactional
    public MaterialResponse create(CreateMaterialRequest request, MultipartFile imageFile) {
        String imageUrl = resolveImageUrl(request.imageUrl(), imageFile);

        LearningMaterial material = new LearningMaterial();
        material.setTitle(request.title().trim());
        material.setContent(request.content().trim());
        material.setCategory(request.category() != null ? request.category().trim() : "general");
        material.setOrderIndex(request.orderIndex() != null ? request.orderIndex() : 0);
        material.setPublished(request.published() == null || request.published());
        material.setImageUrl(imageUrl);

        return mapper.toMaterialResponse(materialRepository.save(material));
    }

    private String resolveImageUrl(String imageUrl, MultipartFile imageFile) {
        String uploaded = imageStorageService.store(imageFile);
        if (uploaded != null) {
            return uploaded;
        }
        if (imageUrl == null || imageUrl.isBlank()) {
            return null;
        }
        String trimmed = imageUrl.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("/api/files/")) {
            return trimmed;
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Image URL must start with http://, https:// or /api/files/");
    }
}
