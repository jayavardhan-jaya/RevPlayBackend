package org.revature.revplaydupe.util;

import org.revature.revplaydupe.common.exception.UnauthorizedException;
import org.springframework.stereotype.Component;

@Component
public class AccessValidator {
    public void requireArtistOrAdmin(String role) {
        String normalizedRole = normalizeRole(role);
        if (!"ARTIST".equalsIgnoreCase(normalizedRole) && !"ADMIN".equalsIgnoreCase(normalizedRole)) {
            throw new UnauthorizedException("Access denied");
        }
    }

    public void requireAdmin(String role) {
        String normalizedRole = normalizeRole(role);
        if (!"ADMIN".equalsIgnoreCase(normalizedRole)) {
            throw new UnauthorizedException("Access denied");
        }
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return "";
        }
        String normalized = role.trim().toUpperCase();
        if (normalized.startsWith("ROLE_")) {
            return normalized.substring(5);
        }
        return normalized;
    }
}
