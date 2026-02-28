package com.revature.revplaydemo.playback.dto.response;

public record TopListenerDto(
        Long userId,
        String username,
        String email,
        String fullName,
        Long playCount
) {
}




