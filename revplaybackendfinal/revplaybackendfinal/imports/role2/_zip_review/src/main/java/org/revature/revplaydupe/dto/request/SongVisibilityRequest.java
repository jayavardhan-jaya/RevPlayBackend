package org.revature.revplaydupe.dto.request;

import org.revature.revplaydupe.enums.ContentVisibility;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SongVisibilityRequest {
    private Boolean isActive;

    @NotNull
    private ContentVisibility visibility;
}
