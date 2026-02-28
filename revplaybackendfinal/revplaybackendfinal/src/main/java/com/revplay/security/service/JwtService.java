package com.revplay.security.service;

import com.revplay.security.AuthenticatedUserPrincipal;
import com.revplay.user.entity.UserEntity;
import io.jsonwebtoken.Claims;
import java.time.Instant;

public interface JwtService {

    String generateAccessToken(UserEntity user);

    String generateRefreshToken(UserEntity user);

    Claims parseToken(String token);

    boolean isAccessToken(String token);

    boolean isRefreshToken(String token);

    AuthenticatedUserPrincipal toPrincipal(String token);

    Instant getExpiry(String token);
}


