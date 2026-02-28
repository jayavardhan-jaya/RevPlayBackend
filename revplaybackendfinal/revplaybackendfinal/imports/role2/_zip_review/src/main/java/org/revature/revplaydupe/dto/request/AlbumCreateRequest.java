package org.revature.revplaydupe.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AlbumCreateRequest {
    @NotNull
    private Long artistId;

    @NotBlank
    private String title;

    private String description;

    private String coverArtUrl;

    private LocalDate releaseDate;
}
