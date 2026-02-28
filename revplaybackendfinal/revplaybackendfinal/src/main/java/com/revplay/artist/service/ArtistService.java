package com.revplay.artist.service;

import com.revplay.artist.dto.request.ArtistCreateRequest;
import com.revplay.artist.dto.request.ArtistUpdateRequest;
import com.revplay.artist.dto.request.ArtistVerifyRequest;
import com.revplay.artist.dto.response.ArtistResponse;
import com.revplay.artist.dto.response.ArtistSummaryResponse;

public interface ArtistService {
    /**
     * Creates an artist profile.
     */
    ArtistResponse createArtist(ArtistCreateRequest request);
    /**
     * Updates an artist profile.
     */
    ArtistResponse updateArtist(Long artistId, ArtistUpdateRequest request);
    /**
     * Fetches an artist profile by id.
     */
    ArtistResponse getArtist(Long artistId);
    /**
     * Verifies an artist (admin only).
     */
    ArtistResponse verifyArtist(Long artistId, ArtistVerifyRequest request);
    /**
     * Returns summary metrics for an artist.
     */
    ArtistSummaryResponse getSummary(Long artistId);
}
