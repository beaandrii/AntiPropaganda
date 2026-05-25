package ua.edu.diploma.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.diploma.domain.entity.Quiz;
import ua.edu.diploma.domain.entity.QuizOption;
import ua.edu.diploma.domain.entity.QuizQuestion;
import ua.edu.diploma.domain.enums.QuestionType;
import ua.edu.diploma.domain.repository.QuizRepository;
import ua.edu.diploma.dto.request.CreateQuizRequest;
import ua.edu.diploma.dto.response.QuizResponse;
import ua.edu.diploma.exception.ApiException;
import ua.edu.diploma.mapper.AppMapper;

@Service
@RequiredArgsConstructor
public class AdminQuizService {

    private final QuizRepository quizRepository;
    private final AppMapper mapper;

    @Transactional
    public QuizResponse createQuiz(CreateQuizRequest request) {
        Quiz quiz = new Quiz();
        quiz.setTitle(request.title().trim());
        quiz.setPassingScore(request.passingScore() != null ? request.passingScore() : 60);
        quiz.setPublished(request.published() == null || request.published());

        int questionIndex = 0;
        for (CreateQuizRequest.CreateQuestionRequest qReq : request.questions()) {
            validateQuestion(qReq, questionIndex);

            QuizQuestion question = new QuizQuestion();
            question.setQuiz(quiz);
            question.setQuestionText(qReq.questionText().trim());
            question.setQuestionType(qReq.questionType() != null ? qReq.questionType() : QuestionType.SINGLE);
            question.setPoints(qReq.points() != null ? qReq.points() : 1);
            question.setOrderIndex(qReq.orderIndex() != null ? qReq.orderIndex() : questionIndex);

            int optionIndex = 0;
            for (CreateQuizRequest.CreateOptionRequest oReq : qReq.options()) {
                QuizOption option = new QuizOption();
                option.setQuestion(question);
                option.setOptionText(oReq.optionText().trim());
                option.setCorrect(Boolean.TRUE.equals(oReq.correct()));
                option.setOrderIndex(oReq.orderIndex() != null ? oReq.orderIndex() : optionIndex);
                question.getOptions().add(option);
                optionIndex++;
            }

            quiz.getQuestions().add(question);
            questionIndex++;
        }

        Quiz saved = quizRepository.saveAndFlush(quiz);
        return mapper.toQuizResponse(saved, true);
    }

    private void validateQuestion(CreateQuizRequest.CreateQuestionRequest qReq, int index) {
        long correctCount = qReq.options().stream().filter(o -> Boolean.TRUE.equals(o.correct())).count();

        if (qReq.options().size() < 2) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Question " + (index + 1) + ": at least 2 options required");
        }

        QuestionType type = qReq.questionType() != null ? qReq.questionType() : QuestionType.SINGLE;

        if (type == QuestionType.SINGLE && correctCount != 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Question " + (index + 1) + ": SINGLE type requires exactly one correct option");
        }

        if (type == QuestionType.MULTIPLE && correctCount < 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Question " + (index + 1) + ": MULTIPLE type requires at least one correct option");
        }
    }
}
