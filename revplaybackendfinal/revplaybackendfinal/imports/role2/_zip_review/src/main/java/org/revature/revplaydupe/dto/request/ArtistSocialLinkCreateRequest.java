package org.revature.revplaydupe.dto.request;

import org.revature.revplaydupe.enums.SocialPlatform;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ArtistSocialLinkCreateRequest {
    @NotNull
    private SocialPlatform platform;

    @NotBlank
    private String url;
}
