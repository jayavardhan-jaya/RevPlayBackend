package com.revature.revplaydemo.discovery.dto.response;

import java.util.List;

public record DiscoverWeeklyResponse(
        Long userId,
        List<DiscoveryRecommendationItemResponse> items
) {
}

