package ua.edu.diploma.mapper;

import org.springframework.stereotype.Component;
import ua.edu.diploma.domain.entity.*;
import ua.edu.diploma.dto.response.*;

import java.util.List;

@Component
public class AppMapper {

    public UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getCreatedAt()
        );
    }

    public AnalysisResponse toAnalysisResponse(TextAnalysis analysis) {
        return new AnalysisResponse(
                analysis.getId(),
                analysis.getInputText(),
                analysis.getRiskLevel(),
                analysis.getPropagandaScore(),
                analysis.getFakeScore(),
                analysis.getDetectedSignals(),
                analysis.getAiExplanation(),
                analysis.getSource(),
                analysis.getCreatedAt()
        );
    }

    public MaterialSummaryResponse toMaterialSummary(LearningMaterial material) {
        return new MaterialSummaryResponse(
                material.getId(),
                material.getTitle(),
                material.getCategory(),
                material.getOrderIndex(),
                material.getImageUrl()
        );
    }

    public MaterialResponse toMaterialResponse(LearningMaterial material) {
        return new MaterialResponse(
                material.getId(),
                material.getTitle(),
                material.getContent(),
                material.getCategory(),
                material.getOrderIndex(),
                material.getImageUrl(),
                material.getCreatedAt()
        );
    }

    public QuizResponse toQuizResponse(Quiz quiz, boolean hideCorrect) {
        List<QuizResponse.QuestionResponse> questions = quiz.getQuestions().stream()
                .map(q -> new QuizResponse.QuestionResponse(
                        q.getId(),
                        q.getQuestionText(),
                        q.getQuestionType(),
                        q.getPoints(),
                        q.getOptions().stream()
                                .map(o -> new QuizResponse.OptionResponse(o.getId(), o.getOptionText()))
                                .toList()
                ))
                .toList();

        return new QuizResponse(quiz.getId(), quiz.getTitle(), quiz.getPassingScore(), questions);
    }

    public QuizAttemptResponse toQuizAttemptResponse(QuizAttempt attempt) {
        int percent = attempt.getMaxScore() == 0
                ? 0
                : (int) Math.round(attempt.getScore() * 100.0 / attempt.getMaxScore());

        return new QuizAttemptResponse(
                attempt.getId(),
                attempt.getQuiz().getId(),
                attempt.getQuiz().getTitle(),
                attempt.getScore(),
                attempt.getMaxScore(),
                percent,
                attempt.isPassed(),
                attempt.getAnswersJson(),
                attempt.getStartedAt(),
                attempt.getFinishedAt()
        );
    }
}
