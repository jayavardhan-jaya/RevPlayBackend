package org.revature.revplaydupe.common.event;

public class SongDeletedEvent {
    private final Long songId;

    public SongDeletedEvent(Long songId) {
        this.songId = songId;
    }

    public Long getSongId() {
        return songId;
    }
}
