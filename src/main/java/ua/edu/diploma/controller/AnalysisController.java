package ua.edu.diploma.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import ua.edu.diploma.dto.request.AnalyzeTextRequest;
import ua.edu.diploma.dto.response.AnalysisResponse;
import ua.edu.diploma.service.AnalysisService;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @PostMapping
    public AnalysisResponse analyze(@Valid @RequestBody AnalyzeTextRequest request) {
        return analysisService.analyze(request);
    }

    @GetMapping
    public Page<AnalysisResponse> history(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return analysisService.history(pageable);
    }

    @GetMapping("/{id}")
    public AnalysisResponse getById(@PathVariable Long id) {
        return analysisService.getById(id);
    }
}
