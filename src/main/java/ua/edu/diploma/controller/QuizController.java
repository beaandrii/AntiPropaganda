package ua.edu.diploma.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ua.edu.diploma.dto.request.QuizSubmitRequest;
import ua.edu.diploma.dto.response.QuizAttemptResponse;
import ua.edu.diploma.dto.response.QuizResponse;
import ua.edu.diploma.dto.response.QuizSummaryResponse;
import ua.edu.diploma.service.QuizService;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @GetMapping
    public List<QuizSummaryResponse> list() {
        return quizService.listPublished();
    }

    @GetMapping("/attempts/my")
    public List<QuizAttemptResponse> myAttempts() {
        return quizService.myAttempts();
    }

    @GetMapping("/{id}")
    public QuizResponse getById(@PathVariable Long id) {
        return quizService.getQuiz(id);
    }

    @PostMapping("/{id}/submit")
    public QuizAttemptResponse submit(@PathVariable Long id,
                                      @Valid @RequestBody QuizSubmitRequest request) {
        return quizService.submit(id, request);
    }
}
