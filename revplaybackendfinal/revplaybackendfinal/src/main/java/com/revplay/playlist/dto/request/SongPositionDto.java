package com.revplay.playlist.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a single song-position pair used in reorder requests.
 */
@Getter
@Setter
public class SongPositionDto {

    @NotNull(message = "Song ID is required")
    @Positive(message = "Song ID must be a positive number")
    private Long songId;

    /**
     * New 1-based position for this song.
     */
    @NotNull(message = "Position is required")
    @Positive(message = "Position must be a positive number")
    private Integer position;
}
