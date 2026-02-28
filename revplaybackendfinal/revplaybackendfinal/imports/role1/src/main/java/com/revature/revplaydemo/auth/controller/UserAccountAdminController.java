package com.revature.revplaydemo.auth.controller;

import com.revature.revplaydemo.auth.dto.request.UpdateUserRoleRequest;
import com.revature.revplaydemo.auth.dto.request.UpdateUserStatusRequest;
import com.revature.revplaydemo.auth.dto.response.SimpleMessageResponse;
import com.revature.revplaydemo.auth.security.AuthenticatedUserPrincipal;
import com.revature.revplaydemo.auth.service.UserAccountAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Role 1 - User Admin", description = "Admin APIs for user role and status management")
public class UserAccountAdminController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserAccountAdminController.class);
    private final UserAccountAdminService userAccountAdminService;

    public UserAccountAdminController(UserAccountAdminService userAccountAdminService) {
        this.userAccountAdminService = userAccountAdminService;
    }

    @PatchMapping("/{userId}/status")
    @Operation(summary = "Activate or deactivate user account")
    public ResponseEntity<SimpleMessageResponse> updateStatus(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserStatusRequest request,
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal
    ) {
        LOGGER.info("Received admin status update request for userId={}", userId);
        return ResponseEntity.ok(userAccountAdminService.updateStatus(userId, request, principal));
    }

    @PatchMapping("/{userId}/role")
    @Operation(summary = "Update user role")
    public ResponseEntity<SimpleMessageResponse> updateRole(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRoleRequest request,
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal
    ) {
        LOGGER.info("Received admin role update request for userId={}", userId);
        return ResponseEntity.ok(userAccountAdminService.updateRole(userId, request, principal));
    }
}
