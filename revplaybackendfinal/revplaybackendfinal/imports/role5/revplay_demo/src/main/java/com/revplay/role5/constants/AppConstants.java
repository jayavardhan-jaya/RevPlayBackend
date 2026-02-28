package com.revplay.role5.constants;

/**
 * Application-wide constants for RevPlay Role 5.
 */
public final class AppConstants {

    private AppConstants() {
        // Utility class – prevent instantiation
    }

    // Pagination defaults
    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 100;

    // Likeable types (used for validation in service layer)
    public static final String LIKEABLE_TYPE_SONG = "SONG";
    public static final String LIKEABLE_TYPE_PODCAST = "PODCAST";

    // Audit action codes
    public static final String ACTION_PLAYLIST_CREATED = "PLAYLIST_CREATED";
    public static final String ACTION_PLAYLIST_DELETED = "PLAYLIST_DELETED";
    public static final String ACTION_SONG_ADDED = "SONG_ADDED";
    public static final String ACTION_SONG_REMOVED = "SONG_REMOVED";
    public static final String ACTION_LIKE_ADDED = "LIKE_ADDED";
    public static final String ACTION_LIKE_REMOVED = "LIKE_REMOVED";
    public static final String ACTION_FOLLOW_ADDED = "FOLLOW_ADDED";
    public static final String ACTION_FOLLOW_REMOVED = "FOLLOW_REMOVED";
    public static final String ACTION_ROLE_CHANGED = "ROLE_CHANGED";
    public static final String ACTION_CONTENT_DELETED = "CONTENT_DELETED";
    public static final String ACTION_ADMIN_ACTION = "ADMIN_ACTION";

    // Entity type codes
    public static final String ENTITY_PLAYLIST = "PLAYLIST";
    public static final String ENTITY_SONG = "SONG";
    public static final String ENTITY_USER = "USER";
    public static final String ENTITY_PODCAST = "PODCAST";
}
