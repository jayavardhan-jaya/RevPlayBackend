package com.revplay.playback.dto.response;

import java.time.Instant;

public record PlayHistoryItemDto(
        Long playId,
        Long userId,
        Long songId,
        Long episodeId,
        Instant playedAt,
        Boolean completed,
        Integer playDurationSeconds
) {
}




