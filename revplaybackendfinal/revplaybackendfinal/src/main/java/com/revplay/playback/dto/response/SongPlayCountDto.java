package com.revplay.playback.dto.response;

public record SongPlayCountDto(
        Long songId,
        String title,
        Long playCount
) {
}




