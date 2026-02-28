package com.revplay.catalog.dto.request;

import com.revplay.catalog.enums.ContentVisibility;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SongVisibilityRequest {
    private Boolean isActive;

    @NotNull
    private ContentVisibility visibility;
}
