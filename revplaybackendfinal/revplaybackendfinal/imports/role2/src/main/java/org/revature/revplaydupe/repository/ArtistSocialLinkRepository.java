package org.revature.revplaydupe.repository;

import java.util.List;

import org.revature.revplaydupe.entity.ArtistSocialLink;
import org.revature.revplaydupe.enums.SocialPlatform;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtistSocialLinkRepository extends JpaRepository<ArtistSocialLink, Long> {
    List<ArtistSocialLink> findByArtistId(Long artistId);
    boolean existsByArtistIdAndPlatform(Long artistId, SocialPlatform platform);
    boolean existsByArtistIdAndPlatformAndLinkIdNot(Long artistId, SocialPlatform platform, Long linkId);
}
