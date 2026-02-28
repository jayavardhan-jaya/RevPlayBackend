package org.revature.revplaydupe.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class SongUpdateRequest {
    @NotBlank
    private String title;

    @NotNull
    @Positive
    @Max(value = 86400, message = "durationSeconds must be at most 86400")
    private Integer durationSeconds;

    private Long albumId;

    private LocalDate releaseDate;
}
