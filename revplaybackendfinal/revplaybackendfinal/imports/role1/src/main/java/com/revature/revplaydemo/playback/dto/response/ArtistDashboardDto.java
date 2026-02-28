package com.revature.revplaydemo.playback.dto.response;

public record ArtistDashboardDto(
        Long artistId,
        Long totalSongs,
        Long totalPlays,
        Long totalFavorites
) {
}




