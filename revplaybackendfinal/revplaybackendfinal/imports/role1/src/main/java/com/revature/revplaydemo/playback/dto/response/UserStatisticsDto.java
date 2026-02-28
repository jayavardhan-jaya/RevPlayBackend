package com.revature.revplaydemo.playback.dto.response;

import java.time.Instant;

public record UserStatisticsDto(
        Long userId,
        Long totalPlaylists,
        Long totalFavoriteSongs,
        Long totalListeningTimeSeconds,
        Long totalSongsPlayed,
        Instant lastUpdated
) {
}




