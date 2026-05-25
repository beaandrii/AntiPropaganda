package ua.edu.diploma.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.diploma.domain.repository.*;
import ua.edu.diploma.dto.response.AdminDashboardResponse;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final TextAnalysisRepository analysisRepository;
    private final QuizAttemptRepository attemptRepository;
    private final LearningMaterialRepository materialRepository;
    private final QuizRepository quizRepository;

    @Transactional(readOnly = true)
    public AdminDashboardResponse dashboard() {
        return new AdminDashboardResponse(
                userRepository.count(),
                analysisRepository.count(),
                attemptRepository.count(),
                materialRepository.findAll().stream().filter(m -> m.isPublished()).count(),
                quizRepository.findAll().stream().filter(q -> q.isPublished()).count()
        );
    }
}
