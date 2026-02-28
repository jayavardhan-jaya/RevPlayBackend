package com.revplay.playlist.mapper;

import com.revplay.playlist.dto.request.CreatePlaylistRequest;
import com.revplay.playlist.dto.response.PlaylistDetailResponse;
import com.revplay.playlist.dto.response.PlaylistResponse;
import com.revplay.playlist.entity.Playlist;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * Mapper between Playlist entity and its DTOs.
 */
@Component
public class PlaylistMapper {

    /**
     * Converts a CreatePlaylistRequest + userId into a new Playlist entity.
     */
    public Playlist toEntity(CreatePlaylistRequest request, Long userId) {
        return Playlist.builder()
                .userId(userId)
                .name(request.getName())
                .description(request.getDescription())
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : true)
                .build();
    }

    /**
     * Converts a Playlist to a summary PlaylistResponse.
     */
    public PlaylistResponse toResponse(Playlist playlist, long songCount, long followerCount) {
        return PlaylistResponse.builder()
                .id(playlist.getId())
                .userId(playlist.getUserId())
                .name(playlist.getName())
                .description(playlist.getDescription())
                .isPublic(playlist.getIsPublic())
                .songCount(songCount)
                .followerCount(followerCount)
                .createdAt(playlist.getCreatedAt())
                .updatedAt(playlist.getUpdatedAt())
                .build();
    }

    /**
     * Converts a Playlist to a detailed response (songs populated separately by
     * service).
     */
    public PlaylistDetailResponse toDetailResponse(Playlist playlist, long songCount, long followerCount) {
        return PlaylistDetailResponse.builder()
                .id(playlist.getId())
                .userId(playlist.getUserId())
                .name(playlist.getName())
                .description(playlist.getDescription())
                .isPublic(playlist.getIsPublic())
                .songCount(songCount)
                .followerCount(followerCount)
                .createdAt(playlist.getCreatedAt())
                .updatedAt(playlist.getUpdatedAt())
                .songs(Collections.emptyList())
                .build();
    }
}
