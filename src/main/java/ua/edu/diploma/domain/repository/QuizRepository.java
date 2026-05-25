package ua.edu.diploma.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ua.edu.diploma.domain.entity.Quiz;

import java.util.List;
import java.util.Optional;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByPublishedTrueOrderByIdAsc();

    @Query("""
            SELECT DISTINCT q FROM Quiz q
            LEFT JOIN FETCH q.questions
            WHERE q.id = :id AND q.published = true
            """)
    Optional<Quiz> findPublishedWithQuestionsById(@Param("id") Long id);
}
