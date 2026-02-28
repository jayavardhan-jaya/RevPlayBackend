package com.revature.revplaydemo.playback.service;

import com.revature.revplaydemo.playback.dto.request.PlaybackPauseRequest;
import com.revature.revplaydemo.playback.dto.request.PlaybackSeekRequest;
import com.revature.revplaydemo.playback.dto.response.PlaybackSessionDto;
import com.revature.revplaydemo.playback.exception.PlaybackNotFoundException;
import com.revature.revplaydemo.playback.exception.PlaybackValidationException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PlaybackSessionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PlaybackSessionService.class);
    // TODO: In production, persist session state to Redis or DB for multi-instance support and restart resilience.
    private final Map<Long, PlaybackSessionDto> sessions = new ConcurrentHashMap<>();

    public PlaybackSessionDto pause(PlaybackPauseRequest request) {
        LOGGER.info("Pausing playback session for userId={}", request == null ? null : request.userId());
        if (request == null || request.userId() == null || request.contentType() == null || request.contentId() == null) {
            throw new PlaybackValidationException("userId, contentType and contentId are required");
        }
        PlaybackSessionDto state = new PlaybackSessionDto(
                request.userId(),
                request.contentType().toUpperCase(),
                request.contentId(),
                request.positionSeconds() == null ? 0 : request.positionSeconds(),
                true,
                Instant.now()
        );
        sessions.put(request.userId(), state);
        return state;
    }

    public PlaybackSessionDto resume(Long userId) {
        LOGGER.info("Resuming playback session for userId={}", userId);
        if (userId == null) {
            throw new PlaybackValidationException("userId is required");
        }
        PlaybackSessionDto existing = sessions.get(userId);
        if (existing == null) {
            throw new PlaybackNotFoundException("No paused session found for user " + userId);
        }
        PlaybackSessionDto resumed = new PlaybackSessionDto(
                existing.userId(),
                existing.contentType(),
                existing.contentId(),
                existing.positionSeconds(),
                false,
                Instant.now()
        );
        sessions.put(userId, resumed);
        return resumed;
    }

    public PlaybackSessionDto get(Long userId) {
        LOGGER.info("Fetching playback session for userId={}", userId);
        if (userId == null) {
            throw new PlaybackValidationException("userId is required");
        }
        PlaybackSessionDto session = sessions.get(userId);
        if (session == null) {
            throw new PlaybackNotFoundException("No session found for user " + userId);
        }
        return session;
    }

    public PlaybackSessionDto seek(PlaybackSeekRequest request) {
        LOGGER.info("Seeking playback session for userId={}", request == null ? null : request.userId());
        if (request == null || request.userId() == null || request.positionSeconds() == null || request.positionSeconds() < 0) {
            throw new PlaybackValidationException("userId and non-negative positionSeconds are required");
        }
        PlaybackSessionDto current = sessions.get(request.userId());
        if (current == null) {
            throw new PlaybackNotFoundException("No session found for user " + request.userId());
        }
        PlaybackSessionDto updated = new PlaybackSessionDto(
                current.userId(),
                current.contentType(),
                current.contentId(),
                request.positionSeconds(),
                current.paused(),
                Instant.now()
        );
        sessions.put(request.userId(), updated);
        return updated;
    }
}


