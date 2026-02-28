package com.revplay.playlist.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Playlist summary response (used in list endpoints).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistResponse {

    private Long id;
    private Long userId;
    private String name;
    private String description;
    private Boolean isPublic;
    private long songCount;
    private long followerCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
