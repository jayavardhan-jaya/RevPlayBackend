package com.revature.revplaydemo.playback.controller;

import com.revature.revplaydemo.playback.dto.response.UserStatisticsDto;
import com.revature.revplaydemo.playback.service.UserStatisticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user-statistics")
public class UserStatisticsController {

    private final UserStatisticsService userStatisticsService;

    public UserStatisticsController(UserStatisticsService userStatisticsService) {
        this.userStatisticsService = userStatisticsService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserStatisticsDto> getByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(userStatisticsService.getByUserId(userId));
    }

    @PostMapping("/{userId}/refresh")
    public ResponseEntity<UserStatisticsDto> refresh(@PathVariable Long userId) {
        return ResponseEntity.ok(userStatisticsService.refreshAndGet(userId));
    }
}

