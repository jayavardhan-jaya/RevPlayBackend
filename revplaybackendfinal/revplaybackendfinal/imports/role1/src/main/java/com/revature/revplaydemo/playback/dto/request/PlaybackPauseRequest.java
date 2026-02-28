package com.revature.revplaydemo.playback.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record PlaybackPauseRequest(
        @NotNull Long userId,
        @NotBlank String contentType,
        @NotNull Long contentId,
        @PositiveOrZero Integer positionSeconds
) {
}




