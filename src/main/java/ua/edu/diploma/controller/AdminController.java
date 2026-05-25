package ua.edu.diploma.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ua.edu.diploma.dto.request.CreateMaterialRequest;
import ua.edu.diploma.dto.request.CreateQuizRequest;
import ua.edu.diploma.dto.response.AdminDashboardResponse;
import ua.edu.diploma.dto.response.MaterialResponse;
import ua.edu.diploma.dto.response.QuizResponse;
import ua.edu.diploma.service.AdminQuizService;
import ua.edu.diploma.service.AdminService;
import ua.edu.diploma.service.LearningService;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final LearningService learningService;
    private final AdminQuizService adminQuizService;

    @GetMapping("/dashboard")
    public AdminDashboardResponse dashboard() {
        return adminService.dashboard();
    }

    @PostMapping(value = "/materials", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialResponse createMaterial(@Valid @RequestBody CreateMaterialRequest request) {
        return learningService.create(request);
    }

    @PostMapping(value = "/materials", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialResponse createMaterialWithImage(
            @RequestParam @NotBlank @Size(max = 500) String title,
            @RequestParam @NotBlank String content,
            @RequestParam(required = false, defaultValue = "general") String category,
            @RequestParam(required = false) Integer orderIndex,
            @RequestParam(required = false, defaultValue = "true") Boolean published,
            @RequestParam(required = false) String imageUrl,
            @RequestParam(required = false) MultipartFile image
    ) {
        CreateMaterialRequest request = new CreateMaterialRequest(
                title, content, category, orderIndex, published, imageUrl
        );
        return learningService.create(request, image);
    }

    @PostMapping("/quizzes")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResponse createQuiz(@Valid @RequestBody CreateQuizRequest request) {
        return adminQuizService.createQuiz(request);
    }
}
