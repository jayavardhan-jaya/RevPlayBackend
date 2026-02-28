package com.revplay.catalog.service;

import com.revplay.catalog.dto.request.AlbumCreateRequest;
import com.revplay.catalog.dto.request.AlbumUpdateRequest;
import com.revplay.catalog.dto.response.AlbumResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AlbumService {
    /**
     * Creates a new album.
     */
    AlbumResponse create(AlbumCreateRequest request);
    /**
     * Updates album metadata.
     */
    AlbumResponse update(Long albumId, AlbumUpdateRequest request);
    /**
     * Fetches album by id.
     */
    AlbumResponse get(Long albumId);
    /**
     * Deletes album by id.
     */
    void delete(Long albumId);
    /**
     * Lists albums by artist with pagination.
     */
    Page<AlbumResponse> listByArtist(Long artistId, Pageable pageable);
    /**
     * Adds a song to an album.
     */
    void addSongToAlbum(Long albumId, Long songId);
    /**
     * Removes a song from an album.
     */
    void removeSongFromAlbum(Long albumId, Long songId);
}
