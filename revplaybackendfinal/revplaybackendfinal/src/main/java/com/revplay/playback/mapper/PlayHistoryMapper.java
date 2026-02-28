package com.revplay.playback.mapper;

import com.revplay.playback.dto.response.PlayHistoryItemDto;
import com.revplay.playback.entity.PlayHistoryEntity;
import org.springframework.stereotype.Component;

@Component
public class PlayHistoryMapper {

    public PlayHistoryItemDto toDto(PlayHistoryEntity entity) {
        return new PlayHistoryItemDto(
                entity.getPlayId(),
                entity.getUserId(),
                entity.getSongId(),
                entity.getEpisodeId(),
                entity.getPlayedAt(),
                entity.getCompleted(),
                entity.getPlayDurationSeconds()
        );
    }
}

