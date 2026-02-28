package com.revature.revplaydemo.playback.service;

import com.revature.revplaydemo.playback.dto.response.PlaybackPreferenceDto;
import com.revature.revplaydemo.playback.enums.RepeatMode;
import com.revature.revplaydemo.playback.exception.PlaybackValidationException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PlaybackPreferenceService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PlaybackPreferenceService.class);
    // TODO: In production, persist playback preferences to Redis or DB for multi-instance support and restart resilience.
    private final Map<Long, RepeatMode> repeatModeByUser = new ConcurrentHashMap<>();

    public PlaybackPreferenceDto setRepeatMode(Long userId, String repeatModeRaw) {
        LOGGER.info("Setting repeat mode for userId={}", userId);
        if (userId == null) {
            throw new PlaybackValidationException("userId is required");
        }
        RepeatMode mode = RepeatMode.from(repeatModeRaw);
        repeatModeByUser.put(userId, mode);
        return new PlaybackPreferenceDto(userId, mode.name());
    }

    public PlaybackPreferenceDto getRepeatMode(Long userId) {
        LOGGER.info("Fetching repeat mode for userId={}", userId);
        if (userId == null) {
            throw new PlaybackValidationException("userId is required");
        }
        RepeatMode mode = repeatModeByUser.getOrDefault(userId, RepeatMode.OFF);
        return new PlaybackPreferenceDto(userId, mode.name());
    }
}
