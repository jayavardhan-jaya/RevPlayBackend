package org.revature.revplaydupe.service;

import java.util.List;

import org.revature.revplaydupe.dto.request.PodcastCategoryCreateRequest;
import org.revature.revplaydupe.dto.response.PodcastCategoryResponse;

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
