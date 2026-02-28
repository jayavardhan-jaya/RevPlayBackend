package com.revplay.analytics.dto.response;

public record SongPopularityDto(
        Long songId,
        String title,
        Long playCount,
        Long favoriteCount
) {
}




