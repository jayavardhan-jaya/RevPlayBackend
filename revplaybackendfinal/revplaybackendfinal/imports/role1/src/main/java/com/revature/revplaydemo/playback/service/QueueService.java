package com.revature.revplaydemo.playback.service;

import com.revature.revplaydemo.playback.dto.request.QueueAddRequest;
import com.revature.revplaydemo.playback.dto.response.QueueItemDto;
import com.revature.revplaydemo.playback.dto.request.QueueReorderRequest;
import com.revature.revplaydemo.playback.entity.QueueItemEntity;
import com.revature.revplaydemo.playback.exception.PlaybackNotFoundException;
import com.revature.revplaydemo.playback.exception.PlaybackValidationException;
import com.revature.revplaydemo.playback.mapper.QueueItemMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import com.revature.revplaydemo.playback.repository.QueueItemRepository;
import com.revature.revplaydemo.playback.util.PlaybackValidationUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QueueService {

    private static final Logger LOGGER = LoggerFactory.getLogger(QueueService.class);
    private static final String USER_EXISTS_SQL = "SELECT COUNT(1) FROM users WHERE user_id = ?";

    private final JdbcTemplate jdbcTemplate;
    private final QueueItemRepository queueItemRepository;
    private final QueueItemMapper queueItemMapper;

    public QueueService(
            JdbcTemplate jdbcTemplate,
            QueueItemRepository queueItemRepository,
            QueueItemMapper queueItemMapper
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.queueItemRepository = queueItemRepository;
        this.queueItemMapper = queueItemMapper;
    }

    @Transactional
    public QueueItemDto addToQueue(QueueAddRequest request) {
        LOGGER.info("Adding content to queue for userId={}", request == null ? null : request.userId());
        validateQueueRequest(request);
        int nextPosition = queueItemRepository.findTopByUserIdOrderByPositionDesc(request.userId())
                .map(item -> item.getPosition() + 1)
                .orElse(1);

        QueueItemEntity entity = new QueueItemEntity();
        entity.setUserId(request.userId());
        entity.setSongId(request.songId());
        entity.setEpisodeId(request.episodeId());
        entity.setPosition(nextPosition);
        entity.setCreatedAt(Instant.now());

        QueueItemEntity saved = queueItemRepository.save(entity);
        return queueItemMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<QueueItemDto> getQueue(Long userId) {
        LOGGER.info("Fetching queue for userId={}", userId);
        requireUser(userId);
        return queueItemRepository.findByUserIdOrderByPositionAscQueueIdAsc(userId)
                .stream()
                .map(queueItemMapper::toDto)
                .toList();
    }

    @Transactional
    public void removeFromQueue(Long queueId) {
        LOGGER.info("Removing queue item queueId={}", queueId);
        QueueItemEntity entity = queueItemRepository.findById(queueId)
                .orElseThrow(() -> new PlaybackNotFoundException("Queue item " + queueId + " not found"));
        queueItemRepository.delete(entity);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public List<QueueItemDto> reorder(QueueReorderRequest request) {
        LOGGER.info("Reordering queue for userId={}", request == null ? null : request.userId());
        if (request.userId() == null || request.queueIdsInOrder() == null || request.queueIdsInOrder().isEmpty()) {
            throw new PlaybackValidationException("userId and queueIdsInOrder are required");
        }
        requireUser(request.userId());

        List<QueueItemEntity> userQueue = queueItemRepository.findByUserIdForUpdate(request.userId());
        Map<Long, QueueItemEntity> byId = userQueue.stream()
                .collect(Collectors.toMap(QueueItemEntity::getQueueId, Function.identity()));

        Set<Long> inputIds = new HashSet<>(request.queueIdsInOrder());
        if (inputIds.size() != request.queueIdsInOrder().size()) {
            throw new PlaybackValidationException("queueIdsInOrder contains duplicate queue IDs");
        }

        List<QueueItemEntity> ordered = new ArrayList<>();
        for (Long queueId : request.queueIdsInOrder()) {
            QueueItemEntity item = byId.get(queueId);
            if (item == null) {
                throw new PlaybackValidationException("Queue item " + queueId + " does not belong to user " + request.userId());
            }
            ordered.add(item);
        }

        int position = 1;
        for (QueueItemEntity item : ordered) {
            item.setPosition(position++);
        }
        queueItemRepository.saveAll(ordered);
        return getQueue(request.userId());
    }

    @Transactional
    public List<QueueItemDto> shuffle(Long userId) {
        LOGGER.info("Shuffling queue for userId={}", userId);
        requireUser(userId);
        List<QueueItemEntity> queue = queueItemRepository.findByUserIdOrderByPositionAscQueueIdAsc(userId);
        if (queue.size() < 2) {
            return queue.stream().map(queueItemMapper::toDto).toList();
        }
        Collections.shuffle(queue, ThreadLocalRandom.current());
        int position = 1;
        for (QueueItemEntity queueItemEntity : queue) {
            queueItemEntity.setPosition(position++);
        }
        return queueItemRepository.saveAll(queue).stream()
                .sorted((left, right) -> {
                    int positionCompare = Integer.compare(left.getPosition(), right.getPosition());
                    if (positionCompare != 0) {
                        return positionCompare;
                    }
                    return Long.compare(left.getQueueId(), right.getQueueId());
                })
                .map(queueItemMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public QueueItemDto next(Long userId, Long currentQueueId) {
        LOGGER.info("Navigating to next queue item for userId={}, currentQueueId={}", userId, currentQueueId);
        return navigate(userId, currentQueueId, true);
    }

    @Transactional(readOnly = true)
    public QueueItemDto previous(Long userId, Long currentQueueId) {
        LOGGER.info("Navigating to previous queue item for userId={}, currentQueueId={}", userId, currentQueueId);
        return navigate(userId, currentQueueId, false);
    }

    private void validateQueueRequest(QueueAddRequest request) {
        if (request == null || request.userId() == null) {
            throw new PlaybackValidationException("userId is required");
        }
        requireUser(request.userId());
        PlaybackValidationUtil.requireExactlyOneContentId(request.songId(), request.episodeId());
    }

    private QueueItemDto navigate(Long userId, Long currentQueueId, boolean forward) {
        if (currentQueueId == null) {
            throw new PlaybackValidationException("currentQueueId is required");
        }
        List<QueueItemDto> queue = getQueue(userId);
        if (queue.isEmpty()) {
            throw new PlaybackNotFoundException("Queue is empty for user " + userId);
        }
        int currentIndex = -1;
        for (int i = 0; i < queue.size(); i++) {
            if (queue.get(i).queueId().equals(currentQueueId)) {
                currentIndex = i;
                break;
            }
        }
        if (currentIndex < 0) {
            throw new PlaybackNotFoundException("Queue item " + currentQueueId + " not found for user " + userId);
        }
        int nextIndex = forward
                ? (currentIndex + 1) % queue.size()
                : (currentIndex - 1 + queue.size()) % queue.size();
        return queue.get(nextIndex);
    }

    private void requireUser(Long userId) {
        Long count = jdbcTemplate.queryForObject(USER_EXISTS_SQL, Long.class, userId);
        if ((count == null ? 0L : count) == 0L) {
            LOGGER.warn("User not found for userId={}", userId);
            throw new PlaybackNotFoundException("User " + userId + " does not exist");
        }
    }

}


