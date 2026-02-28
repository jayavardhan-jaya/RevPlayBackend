package com.revplay.analytics.dto.response;

public record SongRecommendationDto(
        Long songId,
        String title,
        Long artistId,
        String artistName,
        Long score
) {
}




