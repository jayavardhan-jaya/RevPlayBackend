package org.revature.revplaydupe.repository;

import java.util.List;

import org.revature.revplaydupe.entity.ArtistSocialLink;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtistSocialLinkRepository extends JpaRepository<ArtistSocialLink, Long> {
    List<ArtistSocialLink> findByArtistId(Long artistId);
}
