package ua.edu.diploma.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ua.edu.diploma.domain.enums.AnalysisSource;
import ua.edu.diploma.domain.enums.RiskLevel;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "text_analyses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TextAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "input_text", nullable = false, columnDefinition = "TEXT")
    private String inputText;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false)
    private RiskLevel riskLevel;

    @Column(name = "propaganda_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal propagandaScore;

    @Column(name = "fake_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal fakeScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "detected_signals", nullable = false, columnDefinition = "jsonb")
    private List<Map<String, Object>> detectedSignals;

    @Column(name = "ai_explanation", nullable = false, columnDefinition = "TEXT")
    private String aiExplanation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnalysisSource source;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (source == null) {
            source = AnalysisSource.RULES;
        }
        if (detectedSignals == null) {
            detectedSignals = List.of();
        }
    }
}
