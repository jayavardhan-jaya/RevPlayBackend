package com.revplay.playlist.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Response for a user like record.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLikeResponse {

    private Long id;
    private Long userId;
    private Long likeableId;
    private String likeableType;
    private LocalDateTime createdAt;
}
