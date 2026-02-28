package com.revature.revplaydemo.playback.mapper;

import com.revature.revplaydemo.playback.dto.response.PlayHistoryItemDto;
import com.revature.revplaydemo.playback.entity.PlayHistoryEntity;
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

