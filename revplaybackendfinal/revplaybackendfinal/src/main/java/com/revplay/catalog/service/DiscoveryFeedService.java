package com.revplay.catalog.service;

import com.revplay.catalog.dto.response.DiscoverWeeklyResponse;
import com.revplay.catalog.dto.response.DiscoveryFeedResponse;

public interface DiscoveryFeedService {

    DiscoverWeeklyResponse discoverWeekly(Long userId, int limit);

    DiscoveryFeedResponse homeFeed(Long userId, int sectionLimit);
}


