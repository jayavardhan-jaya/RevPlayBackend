package com.revplay.artist.service;

import java.util.List;

import com.revplay.artist.dto.request.ArtistSocialLinkCreateRequest;
import com.revplay.artist.dto.request.ArtistSocialLinkUpdateRequest;
import com.revplay.artist.dto.response.ArtistSocialLinkResponse;

public interface ArtistSocialLinkService {
    /**
     * Creates a social link for an artist.
     */
    ArtistSocialLinkResponse create(Long artistId, ArtistSocialLinkCreateRequest request);
    /**
     * Lists social links for an artist.
     */
    List<ArtistSocialLinkResponse> list(Long artistId);
    /**
     * Updates a social link.
     */
    ArtistSocialLinkResponse update(Long artistId, Long linkId, ArtistSocialLinkUpdateRequest request);
    /**
     * Deletes a social link.
     */
    void delete(Long artistId, Long linkId);
}
