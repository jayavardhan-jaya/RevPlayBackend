package com.revature.revplaydemo.playback.dto.response;

import java.time.Instant;

public record FavoritedUserDto(
        Long userId,
        String username,
        String email,
        String fullName,
        Instant favoritedAt
) {
}




