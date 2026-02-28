package com.revplay.catalog.service;

import com.revplay.catalog.dto.request.PodcastCreateRequest;
import com.revplay.catalog.dto.request.PodcastUpdateRequest;
import com.revplay.catalog.dto.response.PodcastResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PodcastService {
    /**
     * Creates a podcast.
     */
    PodcastResponse create(PodcastCreateRequest request);
    /**
     * Updates a podcast.
     */
    PodcastResponse update(Long podcastId, PodcastUpdateRequest request);
    /**
     * Fetches a podcast by id.
     */
    PodcastResponse get(Long podcastId);
    /**
     * Deletes a podcast by id.
     */
    void delete(Long podcastId);
    /**
     * Lists podcasts by artist with pagination.
     */
    Page<PodcastResponse> listByArtist(Long artistId, Pageable pageable);
    /**
     * Lists recommended podcasts with pagination.
     */
    Page<PodcastResponse> listRecommended(Pageable pageable);
}
