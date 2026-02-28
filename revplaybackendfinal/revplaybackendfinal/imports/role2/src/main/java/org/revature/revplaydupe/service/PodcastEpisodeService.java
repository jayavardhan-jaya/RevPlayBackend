package org.revature.revplaydupe.service;

import org.revature.revplaydupe.dto.request.PodcastEpisodeCreateRequest;
import org.revature.revplaydupe.dto.request.PodcastEpisodeUpdateRequest;
import org.revature.revplaydupe.dto.response.PodcastEpisodeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface PodcastEpisodeService {
    /**
     * Creates a podcast episode with an uploaded audio file.
     */
    PodcastEpisodeResponse create(Long podcastId, PodcastEpisodeCreateRequest request, MultipartFile audioFile);
    /**
     * Updates podcast episode metadata.
     */
    PodcastEpisodeResponse update(Long podcastId, Long episodeId, PodcastEpisodeUpdateRequest request);
    /**
     * Fetches episode by id.
     */
    PodcastEpisodeResponse get(Long podcastId, Long episodeId);
    /**
     * Deletes episode by id.
     */
    void delete(Long podcastId, Long episodeId);
    /**
     * Lists episodes by podcast with pagination.
     */
    Page<PodcastEpisodeResponse> listByPodcast(Long podcastId, Pageable pageable);
    /**
     * Replaces the audio file for an existing episode.
     */
    PodcastEpisodeResponse replaceAudio(Long podcastId, Long episodeId, MultipartFile audioFile);
}
