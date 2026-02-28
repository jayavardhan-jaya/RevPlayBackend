package org.revature.revplaydupe.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AlbumUpdateRequest {
    @NotBlank
    private String title;

    private String description;

    private String coverArtUrl;

    private LocalDate releaseDate;
}
