package com.revature.revplaydemo.playback.controller;

import com.revature.revplaydemo.playback.dto.response.DashboardMetricsDto;
import com.revature.revplaydemo.playback.dto.response.TopArtistDto;
import com.revature.revplaydemo.playback.dto.response.TrendingContentDto;
import com.revature.revplaydemo.playback.dto.response.UserListeningStatsDto;
import com.revature.revplaydemo.playback.enums.TimePeriod;
import com.revature.revplaydemo.playback.security.PlaybackRateLimiterService;
import com.revature.revplaydemo.playback.service.PlaybackAnalyticsService;
import com.revature.revplaydemo.playback.util.PlaybackRequestUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Role 4 - Playback Analytics", description = "Platform analytics and user listening statistics")
public class PlaybackAnalyticsController {

    private final PlaybackAnalyticsService playbackAnalyticsService;
    private final PlaybackRateLimiterService playbackRateLimiterService;

    public PlaybackAnalyticsController(
            PlaybackAnalyticsService playbackAnalyticsService,
            PlaybackRateLimiterService playbackRateLimiterService
    ) {
        this.playbackAnalyticsService = playbackAnalyticsService;
        this.playbackRateLimiterService = playbackRateLimiterService;
    }

    @GetMapping("/trending")
    @Operation(summary = "Get trending songs or podcasts")
    public ResponseEntity<List<TrendingContentDto>> trending(
            @RequestParam String type,
            @RequestParam String period,
            @RequestParam(defaultValue = "20") int limit,
            HttpServletRequest request
    ) {
        playbackRateLimiterService.ensureWithinLimit(
                "analytics:trending:" + PlaybackRequestUtil.resolveClientKey(request),
                30,
                60,
                "Too many analytics requests. Please try again later."
        );
        return ResponseEntity.ok(playbackAnalyticsService.trending(type, TimePeriod.from(period), limit));
    }

    @GetMapping("/top-artists")
    @Operation(summary = "Get most played artists")
    public ResponseEntity<List<TopArtistDto>> topArtists(
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request
    ) {
        playbackRateLimiterService.ensureWithinLimit(
                "analytics:top-artists:" + PlaybackRequestUtil.resolveClientKey(request),
                30,
                60,
                "Too many analytics requests. Please try again later."
        );
        return ResponseEntity.ok(playbackAnalyticsService.topArtists(limit));
    }

    @GetMapping("/top-content")
    @Operation(summary = "Get top songs or podcast episodes by lifetime play count")
    public ResponseEntity<List<TrendingContentDto>> topContent(
            @RequestParam String type,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request
    ) {
        playbackRateLimiterService.ensureWithinLimit(
                "analytics:top-content:" + PlaybackRequestUtil.resolveClientKey(request),
                30,
                60,
                "Too many analytics requests. Please try again later."
        );
        return ResponseEntity.ok(playbackAnalyticsService.topContent(type, limit));
    }

    @GetMapping("/user-stats/{userId}")
    @Operation(summary = "Get listening statistics for a user")
    public ResponseEntity<UserListeningStatsDto> userStats(@PathVariable Long userId) {
        return ResponseEntity.ok(playbackAnalyticsService.userStats(userId));
    }

    @GetMapping("/dashboard-metrics")
    @Operation(summary = "Get platform dashboard metrics")
    public ResponseEntity<DashboardMetricsDto> dashboardMetrics(HttpServletRequest request) {
        playbackRateLimiterService.ensureWithinLimit(
                "analytics:dashboard-metrics:" + PlaybackRequestUtil.resolveClientKey(request),
                30,
                60,
                "Too many analytics requests. Please try again later."
        );
        return ResponseEntity.ok(playbackAnalyticsService.dashboardMetrics());
    }
}


