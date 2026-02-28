package com.revature.revplaydemo.playback.service;

import com.revature.revplaydemo.playback.dto.response.PlaybackPreferenceDto;
import com.revature.revplaydemo.playback.enums.RepeatMode;
import com.revature.revplaydemo.playback.exception.PlaybackValidationException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class PlaybackPreferenceService {

    private final Map<Long, RepeatMode> repeatModeByUser = new ConcurrentHashMap<>();

    public PlaybackPreferenceDto setRepeatMode(Long userId, String repeatModeRaw) {
        if (userId == null) {
            throw new PlaybackValidationException("userId is required");
        }
        RepeatMode mode = RepeatMode.from(repeatModeRaw);
        repeatModeByUser.put(userId, mode);
        return new PlaybackPreferenceDto(userId, mode.name());
    }

    public PlaybackPreferenceDto getRepeatMode(Long userId) {
        if (userId == null) {
            throw new PlaybackValidationException("userId is required");
        }
        RepeatMode mode = repeatModeByUser.getOrDefault(userId, RepeatMode.OFF);
        return new PlaybackPreferenceDto(userId, mode.name());
    }
}

