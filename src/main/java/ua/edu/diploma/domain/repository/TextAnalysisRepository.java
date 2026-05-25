package ua.edu.diploma.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ua.edu.diploma.domain.entity.TextAnalysis;
import ua.edu.diploma.domain.enums.RiskLevel;

import java.math.BigDecimal;
import java.util.Optional;

public interface TextAnalysisRepository extends JpaRepository<TextAnalysis, Long> {

    Page<TextAnalysis> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Optional<TextAnalysis> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    @Query("SELECT AVG(t.propagandaScore) FROM TextAnalysis t WHERE t.user.id = :userId")
    BigDecimal avgPropagandaScoreByUserId(Long userId);

    long countByUserIdAndRiskLevel(Long userId, RiskLevel riskLevel);
}
