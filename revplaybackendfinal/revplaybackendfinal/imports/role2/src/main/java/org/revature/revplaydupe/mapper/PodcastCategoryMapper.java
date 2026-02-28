package org.revature.revplaydupe.mapper;

import org.revature.revplaydupe.dto.request.PodcastCategoryCreateRequest;
import org.revature.revplaydupe.dto.response.PodcastCategoryResponse;
import org.revature.revplaydupe.entity.PodcastCategory;
import org.springframework.stereotype.Component;

@Component
public class PodcastCategoryMapper {
    public PodcastCategory toEntity(PodcastCategoryCreateRequest request) {
        PodcastCategory category = new PodcastCategory();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        return category;
    }

    public PodcastCategoryResponse toResponse(PodcastCategory category) {
        PodcastCategoryResponse response = new PodcastCategoryResponse();
        response.setCategoryId(category.getCategoryId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setCreatedAt(category.getCreatedAt());
        return response;
    }
}
