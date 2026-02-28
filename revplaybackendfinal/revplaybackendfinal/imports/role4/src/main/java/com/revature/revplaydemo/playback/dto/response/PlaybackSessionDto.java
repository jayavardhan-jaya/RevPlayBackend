package com.revature.revplaydemo.playback.dto.response;

import java.time.Instant;

public record PlaybackSessionDto(
        Long userId,
        String contentType,
        Long contentId,
        Integer positionSeconds,
        Boolean paused,
        Instant lastUpdated
) {
}




