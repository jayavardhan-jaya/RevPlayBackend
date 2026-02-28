package com.revature.revplaydemo.discovery.repository;

import com.revature.revplaydemo.discovery.entity.GenreEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GenreRepository extends JpaRepository<GenreEntity, Long> {

    List<GenreEntity> findByIsActiveTrueOrderByNameAscGenreIdAsc();

    Optional<GenreEntity> findByGenreIdAndIsActiveTrue(Long genreId);

    boolean existsByNameIgnoreCaseAndIsActiveTrue(String name);

    boolean existsByNameIgnoreCaseAndIsActiveTrueAndGenreIdNot(String name, Long genreId);

    Optional<GenreEntity> findByNameIgnoreCaseAndIsActiveFalse(String name);
}

