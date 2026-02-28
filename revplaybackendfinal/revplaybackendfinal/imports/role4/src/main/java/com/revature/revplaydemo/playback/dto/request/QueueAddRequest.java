package com.revature.revplaydemo.playback.dto.request;

import com.revature.revplaydemo.playback.validation.ValidQueueContentSelection;
import jakarta.validation.constraints.NotNull;

@ValidQueueContentSelection
public record QueueAddRequest(
        @NotNull Long userId,
        Long songId,
        Long episodeId
) {
}




