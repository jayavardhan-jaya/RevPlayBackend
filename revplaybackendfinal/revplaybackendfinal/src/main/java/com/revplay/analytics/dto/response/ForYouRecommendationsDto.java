package com.revplay.analytics.dto.response;

import java.util.List;

public record ForYouRecommendationsDto(
        Long userId,
        List<SongRecommendationDto> youMightLike,
        List<SongRecommendationDto> popularWithSimilarUsers
) {
}




