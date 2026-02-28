package com.revplay.analytics.service;

import com.revplay.analytics.dto.response.ForYouRecommendationsDto;
import com.revplay.analytics.dto.response.SongRecommendationDto;
import java.util.List;

public interface RecommendationService {

    List<SongRecommendationDto> similarSongs(Long songId, int limit);

    ForYouRecommendationsDto forUser(Long userId, int limit);
}


