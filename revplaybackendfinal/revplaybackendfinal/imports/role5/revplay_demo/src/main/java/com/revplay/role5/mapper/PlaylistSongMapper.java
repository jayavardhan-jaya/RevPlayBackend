package com.revplay.role5.mapper;

import com.revplay.role5.dto.response.PlaylistSongResponse;
import com.revplay.role5.entity.PlaylistSong;
import org.springframework.stereotype.Component;

/**
 * Mapper between PlaylistSong entity and its DTO.
 */
@Component
public class PlaylistSongMapper {

    /**
     * Converts a PlaylistSong entity to a response DTO.
     */
    public PlaylistSongResponse toResponse(PlaylistSong song) {
        return PlaylistSongResponse.builder()
                .id(song.getId())
                .playlistId(song.getPlaylistId())
                .songId(song.getSongId())
                .position(song.getPosition())
                .addedAt(song.getAddedAt())
                .build();
    }
}
