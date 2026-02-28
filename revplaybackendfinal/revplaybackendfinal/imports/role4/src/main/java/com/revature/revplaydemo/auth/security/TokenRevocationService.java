package com.revature.revplaydemo.auth.security;

import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class TokenRevocationService {

    private final Map<String, Instant> revokedTokensByExpiry = new ConcurrentHashMap<>();
    private final Map<Long, Set<String>> issuedTokensByUser = new ConcurrentHashMap<>();
    private final Map<String, Instant> issuedTokenExpiry = new ConcurrentHashMap<>();

    public void registerIssuedToken(Long userId, String token, Instant expiry) {
        if (userId == null || token == null || token.isBlank() || expiry == null) {
            return;
        }
        issuedTokensByUser.computeIfAbsent(userId, key -> ConcurrentHashMap.newKeySet()).add(token);
        issuedTokenExpiry.put(token, expiry);
        cleanupExpired();
    }

    public void revoke(String token, Instant expiry) {
        if (token == null || token.isBlank() || expiry == null) {
            return;
        }
        revokedTokensByExpiry.put(token, expiry);
        cleanupExpired();
    }

    public boolean isRevoked(String token) {
        Instant expiry = revokedTokensByExpiry.get(token);
        if (expiry == null) {
            return false;
        }
        if (expiry.isBefore(Instant.now())) {
            revokedTokensByExpiry.remove(token);
            return false;
        }
        return true;
    }

    public void revokeAllForUser(Long userId) {
        if (userId == null) {
            return;
        }
        Set<String> tokens = issuedTokensByUser.getOrDefault(userId, new HashSet<>());
        for (String token : tokens) {
            Instant expiry = issuedTokenExpiry.get(token);
            if (expiry != null) {
                revokedTokensByExpiry.put(token, expiry);
            }
        }
        issuedTokensByUser.remove(userId);
        cleanupExpired();
    }

    private void cleanupExpired() {
        Instant now = Instant.now();
        revokedTokensByExpiry.entrySet().removeIf(entry -> entry.getValue().isBefore(now));
        issuedTokenExpiry.entrySet().removeIf(entry -> entry.getValue().isBefore(now));
        issuedTokensByUser.values().forEach(tokens -> tokens.removeIf(token -> !issuedTokenExpiry.containsKey(token)));
        issuedTokensByUser.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }
}
