package com.revplay.playlist.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Response for a playlist follow record.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistFollowResponse {

    private Long id;
    private Long playlistId;
    private Long followerUserId;
    private LocalDateTime followedAt;
}
