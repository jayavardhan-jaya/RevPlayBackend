package com.revplay.analytics.service;

import com.revplay.analytics.dto.response.ArtistDashboardDto;
import com.revplay.analytics.dto.response.ListeningTrendPointDto;
import com.revplay.analytics.dto.response.SongPopularityDto;
import com.revplay.analytics.dto.response.TopListenerDto;
import com.revplay.analytics.enums.TrendRange;
import com.revplay.playback.dto.response.FavoritedUserDto;
import com.revplay.playback.dto.response.SongPlayCountDto;
import java.time.LocalDate;
import java.util.List;

public interface ArtistAnalyticsService {

    ArtistDashboardDto dashboard(Long artistId);

    SongPlayCountDto songPlayCount(Long artistId, Long songId);

    List<SongPopularityDto> songPopularity(Long artistId);

    List<FavoritedUserDto> usersWhoFavoritedSongs(Long artistId);

    List<ListeningTrendPointDto> listeningTrends(Long artistId, TrendRange range, LocalDate from, LocalDate to);

    List<TopListenerDto> topListeners(Long artistId, int limit);
}


