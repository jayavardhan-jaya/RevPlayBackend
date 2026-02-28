package com.revature.revplaydemo.playback.service;

import com.revature.revplaydemo.playback.dto.response.ActiveUsersMetricsDto;
import com.revature.revplaydemo.playback.dto.response.ContentPerformanceDto;
import com.revature.revplaydemo.playback.dto.response.DashboardMetricsDto;
import com.revature.revplaydemo.playback.dto.response.GenrePlayCountDto;
import com.revature.revplaydemo.playback.dto.response.UserListeningStatsDto;
import com.revature.revplaydemo.playback.dto.response.TopArtistDto;
import com.revature.revplaydemo.playback.dto.response.TrendingContentDto;
import com.revature.revplaydemo.playback.dto.response.UserStatisticsDto;
import com.revature.revplaydemo.playback.enums.TimePeriod;
import com.revature.revplaydemo.playback.exception.PlaybackValidationException;
import com.revature.revplaydemo.playback.util.PlaybackValidationUtil;
import java.time.Instant;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlaybackAnalyticsService {

    private static final String TRENDING_SONGS_SQL = """
            SELECT 'song' AS type, s.song_id AS content_id, s.title, COUNT(ph.play_id) AS play_count
            FROM play_history ph
            JOIN songs s ON s.song_id = ph.song_id
            WHERE ph.played_at >= ?
            GROUP BY s.song_id, s.title
            ORDER BY play_count DESC
            LIMIT ?
            """;
    private static final String TRENDING_PODCAST_SQL = """
            SELECT 'podcast' AS type, pe.episode_id AS content_id, pe.title, COUNT(ph.play_id) AS play_count
            FROM play_history ph
            JOIN podcast_episodes pe ON pe.episode_id = ph.episode_id
            WHERE ph.played_at >= ?
            GROUP BY pe.episode_id, pe.title
            ORDER BY play_count DESC
            LIMIT ?
            """;
    private static final String TOP_SONGS_SQL = """
            SELECT 'song' AS type, s.song_id AS content_id, s.title, COUNT(ph.play_id) AS play_count
            FROM play_history ph
            JOIN songs s ON s.song_id = ph.song_id
            GROUP BY s.song_id, s.title
            ORDER BY play_count DESC
            LIMIT ?
            """;
    private static final String TOP_PODCASTS_SQL = """
            SELECT 'podcast' AS type, pe.episode_id AS content_id, pe.title, COUNT(ph.play_id) AS play_count
            FROM play_history ph
            JOIN podcast_episodes pe ON pe.episode_id = ph.episode_id
            GROUP BY pe.episode_id, pe.title
            ORDER BY play_count DESC
            LIMIT ?
            """;
    private static final String TOP_ARTISTS_SQL = """
            SELECT a.artist_id, a.display_name, COUNT(ph.play_id) AS play_count
            FROM play_history ph
            JOIN songs s ON s.song_id = ph.song_id
            JOIN artists a ON a.artist_id = s.artist_id
            GROUP BY a.artist_id, a.display_name
            ORDER BY play_count DESC
            LIMIT ?
            """;
    private static final String TOP_GENRES_SQL = """
            SELECT g.name AS genre, COUNT(ph.play_id) AS play_count
            FROM play_history ph
            JOIN songs s ON s.song_id = ph.song_id
            JOIN song_genres sg ON sg.song_id = s.song_id
            JOIN genres g ON g.genre_id = sg.genre_id
            WHERE ph.user_id = ?
            GROUP BY g.name
            ORDER BY play_count DESC
            LIMIT 5
            """;
    private static final String PEAK_HOUR_SQL = """
            SELECT HOUR(played_at) AS peak_hour
            FROM play_history
            WHERE user_id = ?
            GROUP BY HOUR(played_at)
            ORDER BY COUNT(*) DESC
            LIMIT 1
            """;
    private static final String TOTAL_PLAYS_SQL = "SELECT COUNT(*) FROM play_history";
    private static final String PLAYS_LAST_24H_SQL = "SELECT COUNT(*) FROM play_history WHERE played_at >= ?";
    private static final String ACTIVE_USERS_24H_SQL =
            "SELECT COUNT(DISTINCT user_id) FROM play_history WHERE played_at >= ?";
    private static final String ACTIVE_USERS_7D_SQL =
            "SELECT COUNT(DISTINCT user_id) FROM play_history WHERE played_at >= ?";
    private static final String ACTIVE_USERS_30D_SQL =
            "SELECT COUNT(DISTINCT user_id) FROM play_history WHERE played_at >= ?";

    private final JdbcTemplate jdbcTemplate;
    private final UserStatisticsService userStatisticsService;

    public PlaybackAnalyticsService(JdbcTemplate jdbcTemplate, UserStatisticsService userStatisticsService) {
        this.jdbcTemplate = jdbcTemplate;
        this.userStatisticsService = userStatisticsService;
    }

    @Transactional(readOnly = true)
    public List<TrendingContentDto> trending(String type, TimePeriod period, int limit) {
        Instant since = period.sinceNow();
        String normalized = type == null ? "song" : type.toLowerCase();
        PlaybackValidationUtil.requireLimitInRange(limit, 1, 100);
        if ("song".equals(normalized)) {
            return jdbcTemplate.query(TRENDING_SONGS_SQL, (rs, rowNum) -> new TrendingContentDto(
                    rs.getString("type"),
                    rs.getLong("content_id"),
                    rs.getString("title"),
                    rs.getLong("play_count")
            ), since, limit);
        }
        if ("podcast".equals(normalized)) {
            return jdbcTemplate.query(TRENDING_PODCAST_SQL, (rs, rowNum) -> new TrendingContentDto(
                    rs.getString("type"),
                    rs.getLong("content_id"),
                    rs.getString("title"),
                    rs.getLong("play_count")
            ), since, limit);
        }
        throw new PlaybackValidationException("type must be 'song' or 'podcast'");
    }

    @Transactional(readOnly = true)
    public List<TopArtistDto> topArtists(int limit) {
        PlaybackValidationUtil.requireLimitInRange(limit, 1, 100);
        return jdbcTemplate.query(TOP_ARTISTS_SQL, (rs, rowNum) -> new TopArtistDto(
                rs.getLong("artist_id"),
                rs.getString("display_name"),
                rs.getLong("play_count")
        ), limit);
    }

    @Transactional(readOnly = true)
    public List<TrendingContentDto> topContent(String type, int limit) {
        String normalized = type == null ? "song" : type.toLowerCase();
        PlaybackValidationUtil.requireLimitInRange(limit, 1, 100);
        if ("song".equals(normalized)) {
            return jdbcTemplate.query(TOP_SONGS_SQL, (rs, rowNum) -> new TrendingContentDto(
                    rs.getString("type"),
                    rs.getLong("content_id"),
                    rs.getString("title"),
                    rs.getLong("play_count")
            ), limit);
        }
        if ("podcast".equals(normalized)) {
            return jdbcTemplate.query(TOP_PODCASTS_SQL, (rs, rowNum) -> new TrendingContentDto(
                    rs.getString("type"),
                    rs.getLong("content_id"),
                    rs.getString("title"),
                    rs.getLong("play_count")
            ), limit);
        }
        throw new PlaybackValidationException("type must be 'song' or 'podcast'");
    }

    @Transactional
    public UserListeningStatsDto userStats(Long userId) {
        UserStatisticsDto baseStats = userStatisticsService.refreshAndGet(userId);
        List<GenrePlayCountDto> topGenres = jdbcTemplate.query(TOP_GENRES_SQL, (rs, rowNum) -> new GenrePlayCountDto(
                rs.getString("genre"),
                rs.getLong("play_count")
        ), userId);
        Integer peakHour = jdbcTemplate.query(
                PEAK_HOUR_SQL,
                rs -> rs.next() ? rs.getInt("peak_hour") : null,
                userId
        );
        return new UserListeningStatsDto(baseStats, topGenres, peakHour);
    }

    @Transactional(readOnly = true)
    public DashboardMetricsDto dashboardMetrics() {
        Instant now = Instant.now();
        Long totalPlatformPlays = nvl(jdbcTemplate.queryForObject(TOTAL_PLAYS_SQL, Long.class));
        Long playsLast24Hours = nvl(jdbcTemplate.queryForObject(PLAYS_LAST_24H_SQL, Long.class, now.minusSeconds(86400)));
        ActiveUsersMetricsDto activeUsers = new ActiveUsersMetricsDto(
                nvl(jdbcTemplate.queryForObject(ACTIVE_USERS_24H_SQL, Long.class, now.minusSeconds(86400))),
                nvl(jdbcTemplate.queryForObject(ACTIVE_USERS_7D_SQL, Long.class, now.minusSeconds(86400 * 7L))),
                nvl(jdbcTemplate.queryForObject(ACTIVE_USERS_30D_SQL, Long.class, now.minusSeconds(86400 * 30L)))
        );

        TrendingContentDto topSong = trending("song", TimePeriod.MONTHLY, 1).stream().findFirst()
                .orElse(new TrendingContentDto("song", null, null, 0L));
        TrendingContentDto topPodcast = trending("podcast", TimePeriod.MONTHLY, 1).stream().findFirst()
                .orElse(new TrendingContentDto("podcast", null, null, 0L));
        ContentPerformanceDto performance = new ContentPerformanceDto(topSong, topPodcast);

        return new DashboardMetricsDto(totalPlatformPlays, playsLast24Hours, activeUsers, performance);
    }

    private Long nvl(Long value) {
        return value == null ? 0L : value;
    }
}


