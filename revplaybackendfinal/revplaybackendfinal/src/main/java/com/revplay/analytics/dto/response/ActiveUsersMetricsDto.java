package com.revplay.analytics.dto.response;

public record ActiveUsersMetricsDto(
        Long last24Hours,
        Long last7Days,
        Long last30Days
) {
}




