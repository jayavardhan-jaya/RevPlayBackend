package com.revature.revplaydemo.playback.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record PlaybackSeekRequest(
        @NotNull Long userId,
        @NotNull @PositiveOrZero Integer positionSeconds
) {
}
