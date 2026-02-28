package com.revature.revplaydemo.playback.dto.request;

import jakarta.validation.constraints.NotNull;

public record PlaybackResumeRequest(
        @NotNull Long userId
) {
}




