package ua.edu.diploma.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.diploma.analysis.AnalysisResult;
import ua.edu.diploma.analysis.TextAnalyzer;
import ua.edu.diploma.domain.entity.TextAnalysis;
import ua.edu.diploma.domain.entity.User;
import ua.edu.diploma.domain.repository.TextAnalysisRepository;
import ua.edu.diploma.domain.repository.UserRepository;
import ua.edu.diploma.dto.request.AnalyzeTextRequest;
import ua.edu.diploma.dto.response.AnalysisResponse;
import ua.edu.diploma.exception.ApiException;
import ua.edu.diploma.mapper.AppMapper;
import ua.edu.diploma.security.SecurityUtils;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final TextAnalysisRepository analysisRepository;
    private final UserRepository userRepository;
    private final TextAnalyzer analyzer;
    private final AppMapper mapper;

    @Transactional
    public AnalysisResponse analyze(AnalyzeTextRequest request) {
        User user = currentUserEntity();
        AnalysisResult result = analyzer.analyze(request.text());

        TextAnalysis analysis = TextAnalysis.builder()
                .user(user)
                .inputText(request.text().trim())
                .riskLevel(result.riskLevel())
                .propagandaScore(result.propagandaScore())
                .fakeScore(result.fakeScore())
                .detectedSignals(result.detectedSignals())
                .aiExplanation(result.explanation())
                .source(result.source())
                .build();

        return mapper.toAnalysisResponse(analysisRepository.save(analysis));
    }

    @Transactional(readOnly = true)
    public Page<AnalysisResponse> history(Pageable pageable) {
        Long userId = SecurityUtils.currentUser().getId();
        return analysisRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(mapper::toAnalysisResponse);
    }

    @Transactional(readOnly = true)
    public AnalysisResponse getById(Long id) {
        Long userId = SecurityUtils.currentUser().getId();
        TextAnalysis analysis = analysisRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Analysis not found"));
        return mapper.toAnalysisResponse(analysis);
    }

    private User currentUserEntity() {
        return userRepository.findById(SecurityUtils.currentUser().getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
