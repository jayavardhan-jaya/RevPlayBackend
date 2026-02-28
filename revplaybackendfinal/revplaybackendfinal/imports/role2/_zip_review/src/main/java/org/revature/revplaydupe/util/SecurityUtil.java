package org.revature.revplaydupe.util;

import org.revature.revplaydupe.common.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class SecurityUtil {
    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String USER_ROLE_HEADER = "X-User-Role";

    private final HttpServletRequest request;

    public SecurityUtil(HttpServletRequest request) {
        this.request = request;
    }

    public Long getUserId() {
        Long securityContextUserId = getUserIdFromSecurityContext();
        if (securityContextUserId != null) {
            return securityContextUserId;
        }
        String value = request.getHeader(USER_ID_HEADER);
        if (value == null) {
            throw new UnauthorizedException("Missing user id header");
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            throw new UnauthorizedException("Invalid user id header");
        }
    }

    public String getUserRole() {
        String securityContextRole = getRoleFromSecurityContext();
        if (securityContextRole != null) {
            return normalizeRole(securityContextRole);
        }
        String value = request.getHeader(USER_ROLE_HEADER);
        if (value == null) {
            throw new UnauthorizedException("Missing user role header");
        }
        return normalizeRole(value);
    }

    private Long getUserIdFromSecurityContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal == null) {
            return null;
        }

        if (principal instanceof String) {
            return null;
        }

        try {
            Object value = principal.getClass().getMethod("userId").invoke(principal);
            if (value instanceof Long userId) {
                return userId;
            }
            if (value instanceof Number number) {
                return number.longValue();
            }
        } catch (ReflectiveOperationException ignored) {
            // Fallback to headers when Role-1 JWT principal is not present yet.
        }
        return null;
    }

    private String getRoleFromSecurityContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal != null && !(principal instanceof String)) {
            try {
                Object value = principal.getClass().getMethod("role").invoke(principal);
                if (value != null) {
                    return value.toString();
                }
            } catch (ReflectiveOperationException ignored) {
                // Fallback to authorities/header.
            }
        }

        return authentication.getAuthorities().stream()
            .map(authority -> authority.getAuthority())
            .filter(authority -> authority != null && !authority.isBlank())
            .findFirst()
            .orElse(null);
    }

    private String normalizeRole(String rawRole) {
        String role = rawRole.trim().toUpperCase();
        if (role.startsWith("ROLE_")) {
            return role.substring(5);
        }
        return role;
    }
}
