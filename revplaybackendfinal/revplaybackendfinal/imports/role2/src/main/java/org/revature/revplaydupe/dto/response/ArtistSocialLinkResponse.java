package org.revature.revplaydupe.dto.response;

import org.revature.revplaydupe.enums.SocialPlatform;

import lombok.Data;

@Data
public class ArtistSocialLinkResponse {
    private Long linkId;
    private Long artistId;
    private SocialPlatform platform;
    private String url;
}
