package com.revature.revplaydemo.discovery.dto.response;

public record TopArtistItemResponse(
        Long artistId,
        String displayName,
        String artistType,
        Long playCount
) {
}

