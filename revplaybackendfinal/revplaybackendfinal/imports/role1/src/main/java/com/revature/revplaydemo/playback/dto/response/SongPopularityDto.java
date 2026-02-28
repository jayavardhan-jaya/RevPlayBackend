package com.revature.revplaydemo.playback.dto.response;

public record SongPopularityDto(
        Long songId,
        String title,
        Long playCount,
        Long favoriteCount
) {
}




