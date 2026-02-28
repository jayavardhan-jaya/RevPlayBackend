package com.revplay.playlist.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Response for a single song entry within a playlist.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistSongResponse {

    private Long id;
    private Long playlistId;
    private Long songId;
    private Integer position;
    private LocalDateTime addedAt;
}
