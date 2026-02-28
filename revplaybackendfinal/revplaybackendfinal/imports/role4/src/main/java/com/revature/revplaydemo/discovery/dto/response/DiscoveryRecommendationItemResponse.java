package com.revature.revplaydemo.discovery.dto.response;

public record DiscoveryRecommendationItemResponse(
        Long songId,
        String title,
        Long artistId,
        String artistName,
        Long score
) {
}

