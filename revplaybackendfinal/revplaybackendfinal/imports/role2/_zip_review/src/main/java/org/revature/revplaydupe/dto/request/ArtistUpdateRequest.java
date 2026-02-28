package org.revature.revplaydupe.dto.request;

import org.revature.revplaydupe.enums.ArtistType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ArtistUpdateRequest {
    @NotBlank
    private String displayName;

    private String bio;

    private String bannerImageUrl;

    @NotNull
    private ArtistType artistType;
}
