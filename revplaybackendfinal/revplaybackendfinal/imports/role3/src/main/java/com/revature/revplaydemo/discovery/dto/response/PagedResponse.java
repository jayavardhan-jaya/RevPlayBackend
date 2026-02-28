package com.revature.revplaydemo.discovery.dto.response;

import java.util.List;

public record PagedResponse<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages,
        String sortBy,
        String sortDir
) {
}

