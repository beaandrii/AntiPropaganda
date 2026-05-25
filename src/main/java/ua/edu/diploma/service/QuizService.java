package ua.edu.diploma.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.diploma.domain.entity.*;
import ua.edu.diploma.domain.enums.QuestionType;
import ua.edu.diploma.domain.repository.QuizAttemptRepository;
import ua.edu.diploma.domain.repository.QuizRepository;
import ua.edu.diploma.domain.repository.UserRepository;
import ua.edu.diploma.dto.request.QuizSubmitRequest;
import ua.edu.diploma.dto.response.QuizAttemptResponse;
import ua.edu.diploma.dto.response.QuizResponse;
import ua.edu.diploma.dto.response.QuizSummaryResponse;
import ua.edu.diploma.exception.ApiException;
import ua.edu.diploma.mapper.AppMapper;
import ua.edu.diploma.security.SecurityUtils;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final UserRepository userRepository;
    private final AppMapper mapper;

    @Transactional(readOnly = true)
    public List<QuizSummaryResponse> listPublished() {
        return quizRepository.findByPublishedTrueOrderByIdAsc().stream()
                .map(q -> new QuizSummaryResponse(q.getId(), q.getTitle(), q.getPassingScore()))
                .toList();
    }

    @Transactional(readOnly = true)
    public QuizResponse getQuiz(Long quizId) {
        Quiz quiz = loadPublishedQuiz(quizId);
        return mapper.toQuizResponse(quiz, true);
    }

    @Transactional
    public QuizAttemptResponse submit(Long quizId, QuizSubmitRequest request) {
        Quiz quiz = loadPublishedQuiz(quizId);

        User user = userRepository.findById(SecurityUtils.currentUser().getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        Map<Long, QuizQuestion> questionMap = quiz.getQuestions().stream()
                .collect(Collectors.toMap(QuizQuestion::getId, q -> q));

        int score = 0;
        int maxScore = quiz.getQuestions().stream().mapToInt(QuizQuestion::getPoints).sum();
        List<Map<String, Object>> answersJson = new ArrayList<>();

        for (QuizSubmitRequest.AnswerItem answer : request.answers()) {
            QuizQuestion question = questionMap.get(answer.questionId());
            if (question == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown question id: " + answer.questionId());
            }

            Set<Long> selected = new HashSet<>(answer.selectedOptionIds());
            Set<Long> correctIds = question.getOptions().stream()
                    .filter(QuizOption::isCorrect)
                    .map(QuizOption::getId)
                    .collect(Collectors.toSet());

            boolean isCorrect = evaluateAnswer(question.getQuestionType(), selected, correctIds);
            if (isCorrect) {
                score += question.getPoints();
            }

            answersJson.add(Map.of(
                    "questionId", question.getId(),
                    "selectedOptionIds", selected,
                    "correct", isCorrect
            ));
        }

        int percent = maxScore == 0 ? 0 : (int) Math.round(score * 100.0 / maxScore);
        boolean passed = percent >= quiz.getPassingScore();

        QuizAttempt attempt = QuizAttempt.builder()
                .user(user)
                .quiz(quiz)
                .score(score)
                .maxScore(maxScore)
                .passed(passed)
                .answersJson(answersJson)
                .finishedAt(Instant.now())
                .build();

        return mapper.toQuizAttemptResponse(attemptRepository.save(attempt));
    }

    @Transactional(readOnly = true)
    public List<QuizAttemptResponse> myAttempts() {
        return attemptRepository.findByUserIdOrderByStartedAtDesc(SecurityUtils.currentUser().getId())
                .stream()
                .map(mapper::toQuizAttemptResponse)
                .toList();
    }

    private Quiz loadPublishedQuiz(Long quizId) {
        Quiz quiz = quizRepository.findPublishedWithQuestionsById(quizId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Quiz not found"));
        if (quiz.getQuestions().isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Quiz has no questions");
        }
        quiz.getQuestions().forEach(q -> q.getOptions().size());
        return quiz;
    }

    private boolean evaluateAnswer(QuestionType type, Set<Long> selected, Set<Long> correctIds) {
        if (type == QuestionType.SINGLE) {
            return selected.size() == 1 && correctIds.equals(selected);
        }
        return !selected.isEmpty() && selected.equals(correctIds);
    }
}
