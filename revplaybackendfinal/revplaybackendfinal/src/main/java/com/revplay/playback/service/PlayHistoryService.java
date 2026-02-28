package com.revplay.playback.service;

import com.revplay.playback.dto.request.TrackPlayRequest;
import com.revplay.playback.dto.response.PlayHistoryItemDto;
import java.util.List;

public interface PlayHistoryService {

    void trackPlay(TrackPlayRequest request);

    List<PlayHistoryItemDto> getHistory(Long userId);

    List<PlayHistoryItemDto> recentlyPlayed(Long userId);

    long clearHistory(Long userId);
}


