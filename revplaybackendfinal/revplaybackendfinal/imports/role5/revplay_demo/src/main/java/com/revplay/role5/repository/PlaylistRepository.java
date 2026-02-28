package com.revplay.role5.repository;

import com.revplay.role5.entity.Playlist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository for Playlist entity.
 */
@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {

    Page<Playlist> findByUserIdAndIsActiveTrue(Long userId, Pageable pageable);

    Page<Playlist> findByIsPublicTrueAndIsActiveTrue(Pageable pageable);

    long countByUserId(Long userId);

    /**
     * Returns playlists that are either public or owned by the requesting user.
     */
    @Query("SELECT p FROM Playlist p WHERE p.isActive = true AND (p.isPublic = true OR p.userId = :userId) ORDER BY p.createdAt DESC")
    Page<Playlist> findAccessiblePlaylists(@Param("userId") Long userId, Pageable pageable);
}
