package com.revature.revplaydemo.playback.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(
        name = "user_statistics",
        indexes = {
                @Index(name = "idx_user_statistics_user", columnList = "user_id")
        }
)
public class UserStatisticsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stat_id")
    private Long statId;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "total_playlists", nullable = false)
    private Long totalPlaylists;

    @Column(name = "total_favorite_songs", nullable = false)
    private Long totalFavoriteSongs;

    @Column(name = "total_listening_time_seconds", nullable = false)
    private Long totalListeningTimeSeconds;

    @Column(name = "total_songs_played", nullable = false)
    private Long totalSongsPlayed;

    @Column(name = "last_updated", nullable = false)
    private Instant lastUpdated;

    public Long getStatId() {
        return statId;
    }

    public void setStatId(Long statId) {
        this.statId = statId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getTotalPlaylists() {
        return totalPlaylists;
    }

    public void setTotalPlaylists(Long totalPlaylists) {
        this.totalPlaylists = totalPlaylists;
    }

    public Long getTotalFavoriteSongs() {
        return totalFavoriteSongs;
    }

    public void setTotalFavoriteSongs(Long totalFavoriteSongs) {
        this.totalFavoriteSongs = totalFavoriteSongs;
    }

    public Long getTotalListeningTimeSeconds() {
        return totalListeningTimeSeconds;
    }

    public void setTotalListeningTimeSeconds(Long totalListeningTimeSeconds) {
        this.totalListeningTimeSeconds = totalListeningTimeSeconds;
    }

    public Long getTotalSongsPlayed() {
        return totalSongsPlayed;
    }

    public void setTotalSongsPlayed(Long totalSongsPlayed) {
        this.totalSongsPlayed = totalSongsPlayed;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}



