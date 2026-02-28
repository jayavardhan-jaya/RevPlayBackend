package com.revature.revplaydemo.playback.service;

import com.revature.revplaydemo.playback.dto.response.ArtistDashboardDto;
import com.revature.revplaydemo.playback.dto.response.FavoritedUserDto;
import com.revature.revplaydemo.playback.dto.response.ListeningTrendPointDto;
import com.revature.revplaydemo.playback.dto.response.SongPlayCountDto;
import com.revature.revplaydemo.playback.dto.response.SongPopularityDto;
import com.revature.revplaydemo.playback.dto.response.TopListenerDto;
import com.revature.revplaydemo.playback.enums.TrendRange;
import com.revature.revplaydemo.playback.exception.PlaybackNotFoundException;
import com.revature.revplaydemo.playback.exception.PlaybackValidationException;
import com.revature.revplaydemo.playback.util.PlaybackValidationUtil;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ArtistAnalyticsService {

    private static final String ARTIST_EXISTS_SQL = "SELECT COUNT(1) FROM artists WHERE artist_id = ?";
    private static final String DASHBOARD_SQL = """
            SELECT
              ? AS artist_id,
              (SELECT COUNT(*) FROM songs s WHERE s.artist_id = ?) AS total_songs,
              (SELECT COUNT(*) FROM play_history ph
               JOIN songs s ON s.song_id = ph.song_id
               WHERE s.artist_id = ?) AS total_plays,
              (SELECT COUNT(*) FROM user_likes ul
               JOIN songs s ON s.song_id = ul.song_id
               WHERE s.artist_id = ?) AS total_favorites
            """;
    private static final String SONG_PLAY_COUNT_SQL = """
            SELECT s.song_id, s.title, COUNT(ph.play_id) AS play_count
            FROM songs s
            LEFT JOIN play_history ph ON ph.song_id = s.song_id
            WHERE s.artist_id = ? AND s.song_id = ?
            GROUP BY s.song_id, s.title
            """;
    private static final String SONG_POPULARITY_SQL = """
            SELECT
              s.song_id,
              s.title,
              COUNT(DISTINCT ph.play_id) AS play_count,
              COUNT(DISTINCT ul.like_id) AS favorite_count
            FROM songs s
            LEFT JOIN play_history ph ON ph.song_id = s.song_id
            LEFT JOIN user_likes ul ON ul.song_id = s.song_id
            WHERE s.artist_id = ?
            GROUP BY s.song_id, s.title
            ORDER BY play_count DESC, favorite_count DESC, s.song_id ASC
            """;
    private static final String FAVORITED_USERS_SQL = """
            SELECT
              u.user_id,
              u.username,
              u.email,
              up.full_name,
              MAX(ul.created_at) AS favorited_at
            FROM user_likes ul
            JOIN songs s ON s.song_id = ul.song_id
            JOIN users u ON u.user_id = ul.user_id
            LEFT JOIN user_profiles up ON up.user_id = u.user_id
            WHERE s.artist_id = ?
            GROUP BY u.user_id, u.username, u.email, up.full_name
            ORDER BY favorited_at DESC
            """;
    private static final String TOP_LISTENERS_SQL = """
            SELECT
              u.user_id,
              u.username,
              u.email,
              up.full_name,
              COUNT(ph.play_id) AS play_count
            FROM play_history ph
            JOIN songs s ON s.song_id = ph.song_id
            JOIN users u ON u.user_id = ph.user_id
            LEFT JOIN user_profiles up ON up.user_id = u.user_id
            WHERE s.artist_id = ?
            GROUP BY u.user_id, u.username, u.email, up.full_name
            ORDER BY play_count DESC, u.user_id ASC
            LIMIT ?
            """;

    private final JdbcTemplate jdbcTemplate;

    public ArtistAnalyticsService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public ArtistDashboardDto dashboard(Long artistId) {
        requireArtist(artistId);
        return jdbcTemplate.queryForObject(
                DASHBOARD_SQL,
                (rs, rowNum) -> new ArtistDashboardDto(
                        rs.getLong("artist_id"),
                        rs.getLong("total_songs"),
                        rs.getLong("total_plays"),
                        rs.getLong("total_favorites")
                ),
                artistId, artistId, artistId, artistId
        );
    }

    @Transactional(readOnly = true)
    public SongPlayCountDto songPlayCount(Long artistId, Long songId) {
        requireArtist(artistId);
        return jdbcTemplate.query(
                SONG_PLAY_COUNT_SQL,
                (rs, rowNum) -> new SongPlayCountDto(
                        rs.getLong("song_id"),
                        rs.getString("title"),
                        rs.getLong("play_count")
                ),
                artistId,
                songId
        ).stream().findFirst().orElseThrow(
                () -> new PlaybackNotFoundException("Song " + songId + " does not belong to artist " + artistId)
        );
    }

    @Transactional(readOnly = true)
    public List<SongPopularityDto> songPopularity(Long artistId) {
        requireArtist(artistId);
        return jdbcTemplate.query(
                SONG_POPULARITY_SQL,
                (rs, rowNum) -> new SongPopularityDto(
                        rs.getLong("song_id"),
                        rs.getString("title"),
                        rs.getLong("play_count"),
                        rs.getLong("favorite_count")
                ),
                artistId
        );
    }

    @Transactional(readOnly = true)
    public List<FavoritedUserDto> usersWhoFavoritedSongs(Long artistId) {
        requireArtist(artistId);
        return jdbcTemplate.query(
                FAVORITED_USERS_SQL,
                (rs, rowNum) -> new FavoritedUserDto(
                        rs.getLong("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("full_name"),
                        toInstant(rs.getTimestamp("favorited_at"))
                ),
                artistId
        );
    }

    @Transactional(readOnly = true)
    public List<ListeningTrendPointDto> listeningTrends(Long artistId, TrendRange range, LocalDate from, LocalDate to) {
        requireArtist(artistId);
        if (to.isBefore(from)) {
            throw new PlaybackValidationException("'to' date must be greater than or equal to 'from' date");
        }

        String bucketExpression = switch (range) {
            case DAILY -> "DATE(ph.played_at)";
            case WEEKLY -> "YEARWEEK(ph.played_at, 1)";
            case MONTHLY -> "DATE_FORMAT(ph.played_at, '%Y-%m')";
        };

        String sql = """
                SELECT %s AS bucket, COUNT(ph.play_id) AS play_count
                FROM play_history ph
                JOIN songs s ON s.song_id = ph.song_id
                WHERE s.artist_id = ?
                  AND ph.played_at >= ?
                  AND ph.played_at < DATE_ADD(?, INTERVAL 1 DAY)
                GROUP BY bucket
                ORDER BY bucket ASC
                """.formatted(bucketExpression);

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new ListeningTrendPointDto(
                        String.valueOf(rs.getObject("bucket")),
                        rs.getLong("play_count")
                ),
                artistId,
                from,
                to
        );
    }

    @Transactional(readOnly = true)
    public List<TopListenerDto> topListeners(Long artistId, int limit) {
        requireArtist(artistId);
        PlaybackValidationUtil.requireLimitInRange(limit, 1, 100);

        return jdbcTemplate.query(
                TOP_LISTENERS_SQL,
                (rs, rowNum) -> new TopListenerDto(
                        rs.getLong("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("full_name"),
                        rs.getLong("play_count")
                ),
                artistId,
                limit
        );
    }

    private void requireArtist(Long artistId) {
        Long count = jdbcTemplate.queryForObject(ARTIST_EXISTS_SQL, Long.class, artistId);
        if ((count == null ? 0L : count) == 0L) {
            throw new PlaybackNotFoundException("Artist " + artistId + " does not exist");
        }
    }

    private static java.time.Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}



