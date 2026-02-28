package com.revplay.role5.entity;

/**
 * Canonical audit action codes stored in admin audit log records.
 */
public enum AuditActionType {
    PLAYLIST_CREATED,
    PLAYLIST_UPDATED,
    PLAYLIST_DELETED,
    SONG_ADDED,
    SONG_REMOVED,
    SONG_REORDERED,
    LIKE_ADDED,
    LIKE_REMOVED,
    FOLLOW_ADDED,
    FOLLOW_REMOVED,
    ROLE_CHANGED,
    CONTENT_DELETED,
    ADMIN_ACTION
}
