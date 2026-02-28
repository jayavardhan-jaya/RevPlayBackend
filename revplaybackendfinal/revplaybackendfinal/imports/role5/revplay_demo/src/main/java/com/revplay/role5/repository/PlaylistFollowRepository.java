package com.revplay.role5.repository;

import com.revplay.role5.entity.PlaylistFollow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for PlaylistFollow entity.
 */
@Repository
public interface PlaylistFollowRepository extends JpaRepository<PlaylistFollow, Long> {

    List<PlaylistFollow> findByPlaylistId(Long playlistId);

    List<PlaylistFollow> findByFollowerUserId(Long followerUserId);

    boolean existsByPlaylistIdAndFollowerUserId(Long playlistId, Long followerUserId);

    Optional<PlaylistFollow> findByPlaylistIdAndFollowerUserId(Long playlistId, Long followerUserId);

    long countByPlaylistId(Long playlistId);
}
