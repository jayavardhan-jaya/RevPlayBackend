package com.revplay.catalog.service;

import java.util.List;

import com.revplay.catalog.dto.request.PodcastCategoryCreateRequest;
import com.revplay.catalog.dto.response.PodcastCategoryResponse;

public interface PodcastCategoryService {
    /**
     * Creates a podcast category.
     */
    PodcastCategoryResponse create(PodcastCategoryCreateRequest request);
    /**
     * Lists all podcast categories.
     */
    List<PodcastCategoryResponse> list();
}
