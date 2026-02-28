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
        name = "play_history",
        indexes = {
                @Index(name = "idx_play_history_played_at", columnList = "played_at"),
                @Index(name = "idx_play_history_user_played_at", columnList = "user_id, played_at"),
                @Index(name = "idx_play_history_user_song_played_at", columnList = "user_id, song_id, played_at"),
                @Index(name = "idx_play_history_song_played_at", columnList = "song_id, played_at"),
                @Index(name = "idx_play_history_episode_played_at", columnList = "episode_id, played_at")
        }
)
public class PlayHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "play_id")
    private Long playId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "song_id")
    private Long songId;

    @Column(name = "episode_id")
    private Long episodeId;

    @Column(name = "played_at", nullable = false)
    private Instant playedAt;

    @Column(name = "completed")
    private Boolean completed;

    @Column(name = "play_duration_seconds")
    private Integer playDurationSeconds;

    public Long getPlayId() {
        return playId;
    }

    public void setPlayId(Long playId) {
        this.playId = playId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getSongId() {
        return songId;
    }

    public void setSongId(Long songId) {
        this.songId = songId;
    }

    public Long getEpisodeId() {
        return episodeId;
    }

    public void setEpisodeId(Long episodeId) {
        this.episodeId = episodeId;
    }

    public Instant getPlayedAt() {
        return playedAt;
    }

    public void setPlayedAt(Instant playedAt) {
        this.playedAt = playedAt;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public Integer getPlayDurationSeconds() {
        return playDurationSeconds;
    }

    public void setPlayDurationSeconds(Integer playDurationSeconds) {
        this.playDurationSeconds = playDurationSeconds;
    }
}


