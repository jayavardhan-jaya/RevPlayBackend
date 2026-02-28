package org.revature.revplaydupe.service;

import java.util.List;

public interface SongGenreService {
    /**
     * Adds genres to a song while keeping existing assignments.
     */
    void addGenres(Long songId, List<Long> genreIds);

    /**
     * Replaces all genres for a song.
     */
    void replaceGenres(Long songId, List<Long> genreIds);
}
