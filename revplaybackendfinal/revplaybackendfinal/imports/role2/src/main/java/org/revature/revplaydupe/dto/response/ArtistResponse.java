package org.revature.revplaydupe.dto.response;

import java.time.LocalDateTime;

import org.revature.revplaydupe.enums.ArtistType;

import lombok.Data;

@Data
public class ArtistResponse {
    private Long artistId;
    private Long userId;
    private String displayName;
    private String bio;
    private String bannerImageUrl;
    private ArtistType artistType;
    private Boolean verified;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
