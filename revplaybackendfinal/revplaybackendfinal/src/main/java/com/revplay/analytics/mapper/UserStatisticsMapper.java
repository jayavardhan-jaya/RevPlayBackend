package com.revplay.analytics.mapper;

import com.revplay.analytics.dto.response.UserStatisticsDto;
import com.revplay.analytics.entity.UserStatisticsEntity;
import org.springframework.stereotype.Component;

@Component
public class UserStatisticsMapper {

    public UserStatisticsDto toDto(UserStatisticsEntity stats) {
        return new UserStatisticsDto(
                stats.getUserId(),
                stats.getTotalPlaylists(),
                stats.getTotalFavoriteSongs(),
                stats.getTotalListeningTimeSeconds(),
                stats.getTotalSongsPlayed(),
                stats.getLastUpdated()
        );
    }
}

