package com.revplay.playlist.mapper;

import com.revplay.playlist.dto.request.LikeRequest;
import com.revplay.playlist.dto.response.UserLikeResponse;
import com.revplay.playlist.entity.UserLike;
import org.springframework.stereotype.Component;

/**
 * Mapper between UserLike entity and its DTOs.
 */
@Component
public class UserLikeMapper {

    /**
     * Converts a LikeRequest to a new UserLike entity.
     */
    public UserLike toEntity(LikeRequest request, Long userId) {
        return UserLike.builder()
                .userId(userId)
                .likeableId(request.getLikeableId())
                .likeableType(request.getLikeableType().toUpperCase())
                .build();
    }

    /**
     * Converts a UserLike entity to a response DTO.
     */
    public UserLikeResponse toResponse(UserLike like) {
        return UserLikeResponse.builder()
                .id(like.getId())
                .userId(like.getUserId())
                .likeableId(like.getLikeableId())
                .likeableType(like.getLikeableType())
                .createdAt(like.getCreatedAt())
                .build();
    }
}
