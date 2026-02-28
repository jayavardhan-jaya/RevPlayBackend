package com.revplay.catalog.service;

import com.revplay.catalog.dto.request.SongCreateRequest;
import com.revplay.catalog.dto.request.SongUpdateRequest;
import com.revplay.catalog.dto.request.SongVisibilityRequest;
import com.revplay.catalog.dto.response.SongResponse;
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
