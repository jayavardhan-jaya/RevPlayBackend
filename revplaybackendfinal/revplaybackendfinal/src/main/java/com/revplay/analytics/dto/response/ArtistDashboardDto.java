package com.revplay.analytics.dto.response;

public record ArtistDashboardDto(
        Long artistId,
        Long totalSongs,
        Long totalPlays,
        Long totalFavorites
) {
}




