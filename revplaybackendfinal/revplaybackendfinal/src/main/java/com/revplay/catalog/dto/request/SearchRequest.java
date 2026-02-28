package com.revplay.catalog.dto.request;

import com.revplay.catalog.enums.SearchContentType;
import java.time.LocalDate;

public record SearchRequest(
        String query,
        SearchContentType type,
        Long genreId,
        LocalDate releaseDateFrom,
        LocalDate releaseDateTo,
        String artistType,
        int page,
        int size,
        String sortBy,
        String sortDir
) {
}

