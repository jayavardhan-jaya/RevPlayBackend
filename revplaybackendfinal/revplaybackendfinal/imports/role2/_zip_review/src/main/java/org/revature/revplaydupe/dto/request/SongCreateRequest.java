package org.revature.revplaydupe.dto.request;

import java.time.LocalDate;

import org.revature.revplaydupe.enums.ContentVisibility;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class SongCreateRequest {
    @NotNull
    private Long artistId;

    private Long albumId;

    @NotBlank
    private String title;

    @NotNull
    @Positive
    @Max(value = 86400, message = "durationSeconds must be at most 86400")
    private Integer durationSeconds;

    private ContentVisibility visibility;

    private LocalDate releaseDate;
}
