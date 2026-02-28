package org.revature.revplaydupe.common.event;

public class AlbumDeletedEvent {
    private final Long albumId;

    public AlbumDeletedEvent(Long albumId) {
        this.albumId = albumId;
    }

    public Long getAlbumId() {
        return albumId;
    }
}
