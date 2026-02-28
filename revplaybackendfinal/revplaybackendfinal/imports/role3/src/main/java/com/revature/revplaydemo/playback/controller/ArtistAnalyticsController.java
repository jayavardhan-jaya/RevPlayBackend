package com.revature.revplaydemo.playback.controller;

import com.revature.revplaydemo.playback.dto.response.ArtistDashboardDto;
import com.revature.revplaydemo.playback.dto.response.FavoritedUserDto;
import com.revature.revplaydemo.playback.dto.response.ListeningTrendPointDto;
import com.revature.revplaydemo.playback.dto.response.SongPlayCountDto;
import com.revature.revplaydemo.playback.dto.response.SongPopularityDto;
import com.revature.revplaydemo.playback.dto.response.TopListenerDto;
import com.revature.revplaydemo.playback.enums.TrendRange;
import com.revature.revplaydemo.playback.service.ArtistAnalyticsService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics/artists")
public class ArtistAnalyticsController {

    private final ArtistAnalyticsService artistAnalyticsService;

    public ArtistAnalyticsController(ArtistAnalyticsService artistAnalyticsService) {
        this.artistAnalyticsService = artistAnalyticsService;
    }

    @GetMapping("/{artistId}/dashboard")
    public ResponseEntity<ArtistDashboardDto> dashboard(@PathVariable Long artistId) {
        return ResponseEntity.ok(artistAnalyticsService.dashboard(artistId));
    }

    @GetMapping("/{artistId}/songs/{songId}/plays")
    public ResponseEntity<SongPlayCountDto> songPlayCount(
            @PathVariable Long artistId,
            @PathVariable Long songId
    ) {
        return ResponseEntity.ok(artistAnalyticsService.songPlayCount(artistId, songId));
    }

    @GetMapping("/{artistId}/songs/popularity")
    public ResponseEntity<List<SongPopularityDto>> songPopularity(@PathVariable Long artistId) {
        return ResponseEntity.ok(artistAnalyticsService.songPopularity(artistId));
    }

    @GetMapping("/{artistId}/favorites/users")
    public ResponseEntity<List<FavoritedUserDto>> favoritedUsers(@PathVariable Long artistId) {
        return ResponseEntity.ok(artistAnalyticsService.usersWhoFavoritedSongs(artistId));
    }

    @GetMapping("/{artistId}/trends")
    public ResponseEntity<List<ListeningTrendPointDto>> trends(
            @PathVariable Long artistId,
            @RequestParam(defaultValue = "DAILY") String range,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        LocalDate end = to == null ? LocalDate.now() : to;
        LocalDate start = from == null ? end.minusDays(29) : from;
        return ResponseEntity.ok(artistAnalyticsService.listeningTrends(
                artistId,
                TrendRange.from(range),
                start,
                end
        ));
    }

    @GetMapping("/{artistId}/top-listeners")
    public ResponseEntity<List<TopListenerDto>> topListeners(
            @PathVariable Long artistId,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(artistAnalyticsService.topListeners(artistId, limit));
    }
}


