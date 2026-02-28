package com.revature.revplaydemo.playback.mapper;

import com.revature.revplaydemo.playback.dto.response.UserStatisticsDto;
import com.revature.revplaydemo.playback.entity.UserStatisticsEntity;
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

