package org.revature.revplaydupe.repository;

import org.revature.revplaydupe.entity.PodcastCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PodcastCategoryRepository extends JpaRepository<PodcastCategory, Long> {
    boolean existsByNameIgnoreCase(String name);
}
