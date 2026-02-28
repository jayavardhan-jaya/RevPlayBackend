package com.revplay.analytics.service;

import com.revplay.analytics.dto.response.DashboardMetricsDto;
import com.revplay.analytics.dto.response.TopArtistDto;
import com.revplay.analytics.dto.response.TrendingContentDto;
import com.revplay.analytics.dto.response.UserListeningStatsDto;
import com.revplay.analytics.enums.TimePeriod;
import java.util.List;

public interface PlaybackAnalyticsService {

    List<TrendingContentDto> trending(String type, TimePeriod period, int limit);

    List<TopArtistDto> topArtists(int limit);

    List<TrendingContentDto> topContent(String type, int limit);

    UserListeningStatsDto userStats(Long userId);

    DashboardMetricsDto dashboardMetrics();
}


