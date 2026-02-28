package org.revature.revplaydupe.service;

import org.revature.revplaydupe.dto.request.SongCreateRequest;
import org.revature.revplaydupe.dto.request.SongUpdateRequest;
import org.revature.revplaydupe.dto.request.SongVisibilityRequest;
import org.revature.revplaydupe.dto.response.SongResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface SongService {
    /**
     * Creates a song with an uploaded audio file.
     */
    SongResponse create(SongCreateRequest request, MultipartFile audioFile);
    /**
     * Updates song metadata.
     */
    SongResponse update(Long songId, SongUpdateRequest request);
    /**
     * Fetches a song by id.
     */
    SongResponse get(Long songId);
    /**
     * Soft deletes a song by id.
     */
    void delete(Long songId);
    /**
     * Lists songs by artist with pagination.
     */
    Page<SongResponse> listByArtist(Long artistId, Pageable pageable);
    /**
     * Updates song visibility and active flag.
     */
    SongResponse updateVisibility(Long songId, SongVisibilityRequest request);
    /**
     * Replaces the audio file for an existing song.
     */
    SongResponse replaceAudio(Long songId, MultipartFile audioFile);
}
