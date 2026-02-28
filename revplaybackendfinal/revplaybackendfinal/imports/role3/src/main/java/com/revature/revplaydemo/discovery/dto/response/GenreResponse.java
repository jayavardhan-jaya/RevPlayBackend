package com.revature.revplaydemo.discovery.dto.response;

public record GenreResponse(
        Long genreId,
        String name,
        String description,
        Boolean isActive
) {
}
