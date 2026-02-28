package com.revplay.audit.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Immutable audit log record.
 * Records every critical action performed by any role.
 * Can also be inserted by other roles via the internal API.
 *
 * <p>
 * Common action values:
 * PLAYLIST_CREATED, PLAYLIST_DELETED, SONG_ADDED, SONG_REMOVED,
 * LIKE_ADDED, LIKE_REMOVED, FOLLOW_ADDED, FOLLOW_REMOVED,
 * ROLE_CHANGED, CONTENT_DELETED, ADMIN_ACTION
 */
@Entity
@Table(
    name = "admin_audit_logs",
    indexes = {
        @Index(name = "idx_audit_action", columnList = "action"),
        @Index(name = "idx_audit_entity_type", columnList = "entity_type"),
        @Index(name = "idx_audit_timestamp", columnList = "timestamp")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Action code, e.g. PLAYLIST_DELETED, ROLE_CHANGED.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 50)
    private AuditActionType action;

    /**
     * User ID of whoever triggered this action.
     */
    @Column(name = "performed_by", nullable = false)
    private Long performedBy;

    /**
     * Type of entity affected, e.g. PLAYLIST, SONG, USER.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false, length = 50)
    private AuditEntityType entityType;

    /**
     * ID of the affected entity (nullable for bulk actions).
     */
    @Column(name = "entity_id")
    private Long entityId;

    /**
     * Human-readable description of what happened.
     */
    @Column(name = "description", length = 500)
    private String description;

    @CreationTimestamp
    @Column(name = "timestamp", updatable = false)
    private LocalDateTime timestamp;

    @Version
    @Column(name = "version")
    private Long version;
}
