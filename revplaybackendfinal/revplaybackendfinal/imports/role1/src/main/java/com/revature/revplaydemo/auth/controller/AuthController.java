package com.revature.revplaydemo.auth.controller;

import com.revature.revplaydemo.auth.dto.request.ChangePasswordRequest;
import com.revature.revplaydemo.auth.dto.request.ForgotPasswordRequest;
import com.revature.revplaydemo.auth.dto.request.LoginRequest;
import com.revature.revplaydemo.auth.dto.request.RefreshTokenRequest;
import com.revature.revplaydemo.auth.dto.request.RegisterRequest;
import com.revature.revplaydemo.auth.dto.request.ResetPasswordRequest;
import com.revature.revplaydemo.auth.dto.response.AuthTokenResponse;
import com.revature.revplaydemo.auth.dto.response.ForgotPasswordResponse;
import com.revature.revplaydemo.auth.dto.response.SimpleMessageResponse;
import com.revature.revplaydemo.auth.security.AuthenticatedUserPrincipal;
import com.revature.revplaydemo.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Role 1 - Authentication", description = "Authentication and password management APIs")
public class AuthController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user account")
    public ResponseEntity<AuthTokenResponse> register(@Valid @RequestBody RegisterRequest request) {
        LOGGER.info("Received register request for username={}", request.username());
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login with username/email and password")
    public ResponseEntity<AuthTokenResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpServletRequest
    ) {
        LOGGER.info("Received login request");
        return ResponseEntity.ok(authService.login(request, resolveClientKey(httpServletRequest)));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token using refresh token")
    public ResponseEntity<AuthTokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        LOGGER.info("Received refresh token request");
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout and revoke current token")
    public ResponseEntity<SimpleMessageResponse> logout(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        LOGGER.info("Received logout request");
        String token = extractToken(authorizationHeader);
        return ResponseEntity.ok(authService.logout(token));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Generate password reset token")
    public ResponseEntity<ForgotPasswordResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest httpServletRequest
    ) {
        LOGGER.info("Received forgot-password request for email={}", request.email());
        return ResponseEntity.ok(authService.forgotPassword(request, resolveClientKey(httpServletRequest)));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using reset token")
    public ResponseEntity<SimpleMessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        LOGGER.info("Received reset-password request");
        return ResponseEntity.ok(authService.resetPassword(request));
    }

    @PostMapping("/change-password")
    @Operation(summary = "Change password for authenticated user")
    public ResponseEntity<SimpleMessageResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal
    ) {
        LOGGER.info("Received change-password request for userId={}", principal == null ? null : principal.userId());
        return ResponseEntity.ok(authService.changePassword(principal.userId(), request));
    }

    private String extractToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return null;
        }
        return authorizationHeader.substring(7);
    }

    private String resolveClientKey(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
