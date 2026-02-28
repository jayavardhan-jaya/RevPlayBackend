package com.revature.revplaydemo.playback.enums;

import com.revature.revplaydemo.playback.exception.PlaybackValidationException;

public enum RepeatMode {
    OFF,
    ONE,
    ALL;

    public static RepeatMode from(String value) {
        if (value == null || value.isBlank()) {
            throw new PlaybackValidationException("repeatMode is required and must be one of: off, one, all");
        }
        try {
            return RepeatMode.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new PlaybackValidationException("repeatMode must be one of: off, one, all");
        }
    }
}
