package com.revplay.playlist.service;

import com.revplay.common.dto.PagedResponseDto;
import com.revplay.playlist.dto.request.LikeRequest;
import com.revplay.playlist.dto.response.UserLikeResponse;

public interface UserLikeService {

    UserLikeResponse likeContent(LikeRequest request);

    void unlikeContent(Long likeId);

    PagedResponseDto<UserLikeResponse> getUserLikes(Long userId, String likeableType, int page, int size);
}


