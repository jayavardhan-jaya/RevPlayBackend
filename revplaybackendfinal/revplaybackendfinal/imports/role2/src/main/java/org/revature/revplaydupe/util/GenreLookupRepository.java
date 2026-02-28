package org.revature.revplaydupe.util;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class GenreLookupRepository {
    private final JdbcTemplate jdbcTemplate;

    public GenreLookupRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int countExistingGenres(List<Long> genreIds) {
        if (genreIds == null || genreIds.isEmpty()) {
            return 0;
        }
        String inSql = String.join(",", genreIds.stream().map(id -> "?").toList());
        String sql = "select count(*) from genres where genre_id in (" + inSql + ")";
        Integer count = jdbcTemplate.queryForObject(sql, genreIds.toArray(), Integer.class);
        return count == null ? 0 : count;
    }
}
