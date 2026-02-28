package com.revplay.playlist.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Represents a user liking a piece of content.
 * Supports liking songs and podcasts using likeableType = "SONG" | "PODCAST".
 */
@Entity
@Table(name = "user_likes", uniqueConstraints = @UniqueConstraint(name = "uk_user_like", columnNames = { "user_id",
        "likeable_id", "likeable_type" }))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * ID of the liked content (song ID or podcast ID).
     */
    @Column(name = "likeable_id", nullable = false)
    private Long likeableId;

    /**
     * Type of liked content: "SONG" or "PODCAST".
     */
    @Column(name = "likeable_type", nullable = false, length = 20)
    private String likeableType;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Version
    @Column(name = "version")
    private Long version;
}
