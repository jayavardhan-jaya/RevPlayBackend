package com.revature.revplaydemo.playback.dto.response;

import java.util.List;

public record UserListeningStatsDto(
        UserStatisticsDto baseStatistics,
        List<GenrePlayCountDto> topGenres,
        Integer peakListeningHour
) {
}



