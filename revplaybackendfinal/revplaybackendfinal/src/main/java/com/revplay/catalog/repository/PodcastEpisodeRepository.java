package com.revplay.catalog.repository;

import com.revplay.catalog.entity.PodcastEpisode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PodcastEpisodeRepository extends JpaRepository<PodcastEpisode, Long> {
    Page<PodcastEpisode> findByPodcastId(Long podcastId, Pageable pageable);
}
