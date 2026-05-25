package ua.edu.diploma.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ua.edu.diploma.dto.response.MaterialResponse;
import ua.edu.diploma.dto.response.MaterialSummaryResponse;
import ua.edu.diploma.service.LearningService;

import java.util.List;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class LearningController {

    private final LearningService learningService;

    @GetMapping
    public List<MaterialSummaryResponse> list() {
        return learningService.listPublished();
    }

    @GetMapping("/{id}")
    public MaterialResponse getById(@PathVariable Long id) {
        return learningService.getPublished(id);
    }
}
