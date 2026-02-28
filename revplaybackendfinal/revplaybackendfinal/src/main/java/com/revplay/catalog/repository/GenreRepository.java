package com.revplay.catalog.repository;

import com.revplay.catalog.entity.GenreEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GenreRepository extends JpaRepository<GenreEntity, Long> {

    List<GenreEntity> findByIsActiveTrueOrderByNameAscGenreIdAsc();

    Optional<GenreEntity> findByGenreIdAndIsActiveTrue(Long genreId);

    boolean existsByNameIgnoreCaseAndIsActiveTrue(String name);

    boolean existsByNameIgnoreCaseAndIsActiveTrueAndGenreIdNot(String name, Long genreId);

    Optional<GenreEntity> findByNameIgnoreCaseAndIsActiveFalse(String name);

    long countByGenreIdIn(List<Long> genreIds);
}
