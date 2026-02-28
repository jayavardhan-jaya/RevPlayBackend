CREATE INDEX IF NOT EXISTS idx_audit_performed_by_timestamp
    ON admin_audit_logs (performed_by, timestamp);

CREATE INDEX IF NOT EXISTS idx_audit_entity_type_entity_id_timestamp
    ON admin_audit_logs (entity_type, entity_id, timestamp);

CREATE INDEX IF NOT EXISTS idx_playlists_user_visibility_active
    ON playlists (user_id, is_public, is_active);

CREATE INDEX IF NOT EXISTS idx_playlist_songs_lookup
    ON playlist_songs (playlist_id, position, song_id);

CREATE INDEX IF NOT EXISTS idx_play_history_user_song_episode_played
    ON play_history (user_id, song_id, episode_id, played_at);

CREATE INDEX IF NOT EXISTS idx_users_role_active
    ON users (role, is_active);
