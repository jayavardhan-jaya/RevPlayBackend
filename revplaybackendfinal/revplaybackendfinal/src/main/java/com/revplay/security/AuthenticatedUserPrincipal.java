package com.revplay.security;

import com.revplay.user.enums.UserRole;

public record AuthenticatedUserPrincipal(
        Long userId,
        String username,
        UserRole role
) {
}
