package org.revature.revplaydupe.common.event;

public class PodcastEpisodeDeletedEvent {
    private final Long episodeId;

    public PodcastEpisodeDeletedEvent(Long episodeId) {
        this.episodeId = episodeId;
    }

    public Long getEpisodeId() {
        return episodeId;
    }
}
