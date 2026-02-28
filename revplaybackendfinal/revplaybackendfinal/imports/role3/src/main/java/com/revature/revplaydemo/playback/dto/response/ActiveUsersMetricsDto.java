package com.revature.revplaydemo.playback.dto.response;

public record ActiveUsersMetricsDto(
        Long last24Hours,
        Long last7Days,
        Long last30Days
) {
}




