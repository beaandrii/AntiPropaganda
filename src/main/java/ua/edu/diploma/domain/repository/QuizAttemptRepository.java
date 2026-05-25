package ua.edu.diploma.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ua.edu.diploma.domain.entity.QuizAttempt;

import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    List<QuizAttempt> findByUserIdOrderByStartedAtDesc(Long userId);

    Optional<QuizAttempt> findByIdAndUserId(Long id, Long userId);

    long countByUserIdAndPassedTrue(Long userId);

    @Query("SELECT AVG(CASE WHEN a.maxScore = 0 THEN 0.0 ELSE (a.score * 100.0 / a.maxScore) END) FROM QuizAttempt a WHERE a.user.id = :userId AND a.finishedAt IS NOT NULL")
    Double avgPercentScoreByUserId(Long userId);
}
