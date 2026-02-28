package com.revplay.analytics.dto.response;

public record TrendingContentDto(
        String type,
        Long contentId,
        String title,
        Long playCount
) {
}




