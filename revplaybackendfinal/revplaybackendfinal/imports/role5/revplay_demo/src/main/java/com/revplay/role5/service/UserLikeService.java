package com.revplay.role5.service;

import com.revplay.role5.dto.request.LikeRequest;
import com.revplay.role5.dto.response.PagedResponse;
import com.revplay.role5.dto.response.UserLikeResponse;
import com.revplay.role5.entity.UserLike;
import com.revplay.role5.exception.DuplicateResourceException;
import com.revplay.role5.exception.ResourceNotFoundException;
import com.revplay.role5.mapper.UserLikeMapper;
import com.revplay.role5.repository.UserLikeRepository;
import com.revplay.role5.util.AuthContextUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for user likes/favorites management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserLikeService {

    private final UserLikeRepository userLikeRepository;
    private final UserLikeMapper userLikeMapper;
    private final AuditLogService auditLogService;
    private final AuthContextUtil authContextUtil;
    private final ContentReferenceValidationService contentReferenceValidationService;

    /**
     * Likes a piece of content (song or podcast).
     * Prevents duplicate likes.
     *
     * @param request like request containing userId, likeableId, likeableType
     * @return the created like response
     */
    @Transactional
    public UserLikeResponse likeContent(LikeRequest request) {
        Long currentUserId = authContextUtil.requireCurrentUserId();
        String type = request.getLikeableType().toUpperCase();
        contentReferenceValidationService.validateLikeTargetExists(type, request.getLikeableId());

        boolean alreadyLiked = userLikeRepository.existsByUserIdAndLikeableIdAndLikeableType(
                currentUserId, request.getLikeableId(), type);

        if (alreadyLiked) {
            throw new DuplicateResourceException(
                    "User " + currentUserId + " has already liked this " + type.toLowerCase());
        }

        UserLike entity = userLikeMapper.toEntity(request, currentUserId);
        UserLike saved = userLikeRepository.save(entity);

        auditLogService.logInternal(
                "LIKE_ADDED",
                currentUserId,
                type,
                request.getLikeableId(),
                "User liked " + type.toLowerCase() + " with id " + request.getLikeableId());

        log.info("User {} liked {} {}", currentUserId, type, request.getLikeableId());
        return userLikeMapper.toResponse(saved);
    }

    /**
     * Removes a like by its ID, with ownership verification.
     *
     * @param likeId the like record ID
     * @param userId the user performing the action
     */
    @Transactional
    public void unlikeContent(Long likeId) {
        Long currentUserId = authContextUtil.requireCurrentUserId();
        UserLike like = userLikeRepository.findById(likeId)
                .orElseThrow(() -> new ResourceNotFoundException("Like", likeId));

        if (!like.getUserId().equals(currentUserId)) {
            throw new com.revplay.role5.exception.AccessDeniedException(
                    "You can only remove your own likes");
        }

        userLikeRepository.delete(like);

        auditLogService.logInternal(
                "LIKE_REMOVED",
                currentUserId,
                like.getLikeableType(),
                like.getLikeableId(),
                "User removed like for " + like.getLikeableType().toLowerCase() + " " + like.getLikeableId());

        log.info("User {} removed like {} for {} {}", currentUserId, likeId,
                like.getLikeableType(), like.getLikeableId());
    }

    /**
     * Returns a paginated list of all content liked by a user,
     * optionally filtered by content type.
     *
     * @param userId       the user's ID
     * @param likeableType optional content type filter ("SONG" or "PODCAST")
     * @param page         page number (0-based)
     * @param size         page size
     * @return paginated likes
     */
    @Transactional(readOnly = true)
    public PagedResponse<UserLikeResponse> getUserLikes(
            Long userId, String likeableType, int page, int size) {
        Long currentUserId = authContextUtil.requireCurrentUserId();
        if (!currentUserId.equals(userId) && !authContextUtil.hasRole("ADMIN")) {
            throw new com.revplay.role5.exception.AccessDeniedException(
                    "You can only view your own likes");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<UserLike> resultPage;

        if (likeableType != null && !likeableType.isBlank()) {
            resultPage = userLikeRepository.findByUserIdAndLikeableType(
                    userId, likeableType.toUpperCase(), pageable);
        } else {
            resultPage = userLikeRepository.findByUserId(userId, pageable);
        }

        Page<UserLikeResponse> responsePage = resultPage.map(userLikeMapper::toResponse);
        return PagedResponse.of(responsePage);
    }
}
