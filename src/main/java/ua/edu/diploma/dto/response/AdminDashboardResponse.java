package ua.edu.diploma.dto.response;

public record AdminDashboardResponse(
        long totalUsers,
        long totalAnalyses,
        long totalQuizAttempts,
        long publishedMaterials,
        long publishedQuizzes
) {
}
