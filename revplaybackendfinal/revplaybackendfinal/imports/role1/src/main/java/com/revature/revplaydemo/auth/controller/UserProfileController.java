package com.revature.revplaydemo.auth.controller;

import com.revature.revplaydemo.auth.dto.request.UpdateProfileRequest;
import com.revature.revplaydemo.auth.dto.response.UserProfileResponse;
import com.revature.revplaydemo.auth.security.AuthenticatedUserPrincipal;
import com.revature.revplaydemo.auth.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/profile")
@Tag(name = "Role 1 - User Profile", description = "User profile read and update APIs")
public class UserProfileController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserProfileController.class);
    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user profile by userId")
    public ResponseEntity<UserProfileResponse> getProfile(
            @PathVariable Long userId,
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal
    ) {
        LOGGER.info("Received get profile request for userId={}", userId);
        return ResponseEntity.ok(userProfileService.getProfile(userId, principal));
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Update user profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateProfileRequest request,
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal
    ) {
        LOGGER.info("Received update profile request for userId={}", userId);
        return ResponseEntity.ok(userProfileService.updateProfile(userId, request, principal));
    }
}
