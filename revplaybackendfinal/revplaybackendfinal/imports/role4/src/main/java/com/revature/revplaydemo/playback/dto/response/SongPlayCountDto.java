package com.revature.revplaydemo.playback.dto.response;

public record SongPlayCountDto(
        Long songId,
        String title,
        Long playCount
) {
}




