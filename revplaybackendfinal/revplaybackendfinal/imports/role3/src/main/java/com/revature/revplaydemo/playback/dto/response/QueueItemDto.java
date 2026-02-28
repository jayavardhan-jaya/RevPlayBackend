package com.revature.revplaydemo.playback.dto.response;

import java.time.Instant;

public record QueueItemDto(
        Long queueId,
        Long userId,
        Long songId,
        Long episodeId,
        Integer position,
        Instant createdAt
) {
}




