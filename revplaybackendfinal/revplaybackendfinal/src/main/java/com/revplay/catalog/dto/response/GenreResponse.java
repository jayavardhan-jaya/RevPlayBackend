package com.revplay.catalog.dto.response;

public record GenreResponse(
        Long genreId,
        String name,
        String description,
        Boolean isActive
) {
}
