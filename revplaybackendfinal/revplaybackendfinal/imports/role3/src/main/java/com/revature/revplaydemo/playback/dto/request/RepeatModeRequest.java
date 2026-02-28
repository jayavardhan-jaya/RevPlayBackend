package com.revature.revplaydemo.playback.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RepeatModeRequest(
        @NotNull Long userId,
        @NotBlank String repeatMode
) {
}
