package com.revplay.playlist.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * Request body for adding a song to a playlist.
 * Position is optional; if omitted the song is appended at the end.
 */
@Getter
@Setter
public class AddSongToPlaylistRequest {

    @NotNull(message = "Song ID is required")
    @Positive(message = "Song ID must be a positive number")
    private Long songId;

    /**
     * Desired 1-based position in the playlist.
     * If null, song is appended after the last existing track.
     */
    @Positive(message = "Position must be a positive number")
    private Integer position;
}
