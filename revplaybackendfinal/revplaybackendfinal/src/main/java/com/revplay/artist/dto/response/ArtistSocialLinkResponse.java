package com.revplay.artist.dto.response;

import com.revplay.catalog.enums.SocialPlatform;

import lombok.Data;

@Data
public class ArtistSocialLinkResponse {
    private Long linkId;
    private Long artistId;
    private SocialPlatform platform;
    private String url;
}
