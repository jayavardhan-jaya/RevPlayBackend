package com.revplay.analytics.dto.response;

public record DashboardMetricsDto(
        Long totalPlatformPlays,
        Long playsLast24Hours,
        ActiveUsersMetricsDto activeUsers,
        ContentPerformanceDto contentPerformance
) {
}




