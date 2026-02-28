package org.revature.revplaydupe.common.event;

public class PodcastDeletedEvent {
    private final Long podcastId;

    public PodcastDeletedEvent(Long podcastId) {
        this.podcastId = podcastId;
    }

    public Long getPodcastId() {
        return podcastId;
    }
}
