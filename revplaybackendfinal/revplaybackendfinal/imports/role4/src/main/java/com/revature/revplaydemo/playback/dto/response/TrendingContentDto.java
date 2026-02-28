package com.revature.revplaydemo.playback.dto.response;

public record TrendingContentDto(
        String type,
        Long contentId,
        String title,
        Long playCount
) {
}




