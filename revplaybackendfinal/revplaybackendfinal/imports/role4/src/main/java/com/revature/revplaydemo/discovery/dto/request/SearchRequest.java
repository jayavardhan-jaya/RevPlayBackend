package com.revature.revplaydemo.discovery.dto.request;

import com.revature.revplaydemo.discovery.enums.SearchContentType;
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

