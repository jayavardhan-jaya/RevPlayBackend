package com.revature.revplaydemo.playback.controller;

import com.revature.revplaydemo.playback.dto.response.DashboardMetricsDto;
import com.revature.revplaydemo.playback.dto.response.TopArtistDto;
import com.revature.revplaydemo.playback.dto.response.TrendingContentDto;
import com.revature.revplaydemo.playback.dto.response.UserListeningStatsDto;
import com.revature.revplaydemo.playback.enums.TimePeriod;
import com.revature.revplaydemo.playback.service.PlaybackAnalyticsService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
public class PlaybackAnalyticsController {

    private final PlaybackAnalyticsService playbackAnalyticsService;

    public PlaybackAnalyticsController(PlaybackAnalyticsService playbackAnalyticsService) {
        this.playbackAnalyticsService = playbackAnalyticsService;
    }

    @GetMapping("/trending")
    public ResponseEntity<List<TrendingContentDto>> trending(
            @RequestParam String type,
            @RequestParam String period,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return ResponseEntity.ok(playbackAnalyticsService.trending(type, TimePeriod.from(period), limit));
    }

    @GetMapping("/top-artists")
    public ResponseEntity<List<TopArtistDto>> topArtists(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(playbackAnalyticsService.topArtists(limit));
    }

    @GetMapping("/top-content")
    public ResponseEntity<List<TrendingContentDto>> topContent(
            @RequestParam String type,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(playbackAnalyticsService.topContent(type, limit));
    }

    @GetMapping("/user-stats/{userId}")
    public ResponseEntity<UserListeningStatsDto> userStats(@PathVariable Long userId) {
        return ResponseEntity.ok(playbackAnalyticsService.userStats(userId));
    }

    @GetMapping("/dashboard-metrics")
    public ResponseEntity<DashboardMetricsDto> dashboardMetrics() {
        return ResponseEntity.ok(playbackAnalyticsService.dashboardMetrics());
    }
}


