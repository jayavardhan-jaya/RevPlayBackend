package com.revplay.playback.service;

import com.revplay.playback.dto.request.QueueAddRequest;
import com.revplay.playback.dto.request.QueueReorderRequest;
import com.revplay.playback.dto.response.QueueItemDto;
import java.util.List;

public interface QueueService {

    QueueItemDto addToQueue(QueueAddRequest request);

    List<QueueItemDto> getQueue(Long userId);

    void removeFromQueue(Long queueId);

    List<QueueItemDto> reorder(QueueReorderRequest request);

    QueueItemDto next(Long userId, Long currentQueueId);

    QueueItemDto previous(Long userId, Long currentQueueId);
}

