package com.revature.revplaydemo.playback.enums;

import com.revature.revplaydemo.playback.exception.PlaybackValidationException;

public enum TrendRange {
    DAILY,
    WEEKLY,
    MONTHLY;

    public static TrendRange from(String value) {
        try {
            return TrendRange.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new PlaybackValidationException("range must be one of: daily, weekly, monthly");
        }
    }
}



