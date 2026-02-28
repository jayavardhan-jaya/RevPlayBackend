package org.revature.revplaydupe.repository;

import java.util.Optional;

import org.revature.revplaydupe.entity.Artist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtistRepository extends JpaRepository<Artist, Long> {
    Optional<Artist> findByUserId(Long userId);
}
