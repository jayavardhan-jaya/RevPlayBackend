package com.revplay.playlist.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Request body for reordering songs within a playlist.
 */
@Getter
@Setter
public class ReorderPlaylistSongsRequest {

    @NotEmpty(message = "Song positions list must not be empty")
    @Valid
    private List<SongPositionDto> songs;
}
