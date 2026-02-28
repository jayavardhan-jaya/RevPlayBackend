package org.revature.revplaydupe.service;

import org.revature.revplaydupe.dto.request.ArtistCreateRequest;
import org.revature.revplaydupe.dto.request.ArtistUpdateRequest;
import org.revature.revplaydupe.dto.request.ArtistVerifyRequest;
import org.revature.revplaydupe.dto.response.ArtistResponse;
import org.revature.revplaydupe.dto.response.ArtistSummaryResponse;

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
