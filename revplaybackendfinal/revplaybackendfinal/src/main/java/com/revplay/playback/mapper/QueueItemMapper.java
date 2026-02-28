package com.revplay.playback.mapper;

import com.revplay.playback.dto.response.QueueItemDto;
import com.revplay.playback.entity.QueueItemEntity;
import org.springframework.stereotype.Component;

@Component
public class QueueItemMapper {

    public QueueItemDto toDto(QueueItemEntity entity) {
        return new QueueItemDto(
                entity.getQueueId(),
                entity.getUserId(),
                entity.getSongId(),
                entity.getEpisodeId(),
                entity.getPosition(),
                entity.getCreatedAt()
        );
    }
}

