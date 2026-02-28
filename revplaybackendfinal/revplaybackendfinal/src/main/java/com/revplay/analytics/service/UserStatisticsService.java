package com.revplay.analytics.service;

import com.revplay.analytics.dto.response.UserStatisticsDto;

public interface UserStatisticsService {

    UserStatisticsDto getByUserId(Long userId);

    UserStatisticsDto refreshAndGet(Long userId);
}


