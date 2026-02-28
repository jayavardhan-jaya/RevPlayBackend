package org.revature.revplaydupe.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.revature.revplaydupe.enums.ContentVisibility;

@Data
public class PodcastCreateRequest {
    @NotNull
    private Long artistId;

    @NotNull
    private Long categoryId;

    @NotBlank
    private String title;

    private String description;

    private String coverImageUrl;

    private ContentVisibility visibility;
}
