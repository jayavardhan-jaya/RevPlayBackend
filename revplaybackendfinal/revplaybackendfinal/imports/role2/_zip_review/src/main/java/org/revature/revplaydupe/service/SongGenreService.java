package org.revature.revplaydupe.service;

import java.util.List;

public interface SongGenreService {
    /**
     * Replaces all genres for a song.
     */
    void replaceGenres(Long songId, List<Long> genreIds);
}
