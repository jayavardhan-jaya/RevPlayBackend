package com.revplay.playback.dto.request;

import com.revplay.playback.validation.ValidQueueContentSelection;
import jakarta.validation.constraints.NotNull;

@ValidQueueContentSelection
public record QueueAddRequest(
        @NotNull Long userId,
        Long songId,
        Long episodeId
) {
}




