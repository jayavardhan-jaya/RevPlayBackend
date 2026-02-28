package com.revature.revplaydemo.discovery.security;

import com.revature.revplaydemo.discovery.exception.DiscoveryValidationException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class DiscoveryRateLimiterService {

    private final Map<String, Deque<Instant>> requestWindows = new ConcurrentHashMap<>();

    public void ensureWithinLimit(String key, int maxRequests, int windowSeconds, String message) {
        Instant now = Instant.now();
        Deque<Instant> window = requestWindows.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        synchronized (window) {
            Instant threshold = now.minusSeconds(windowSeconds);
            while (!window.isEmpty() && window.peekFirst().isBefore(threshold)) {
                window.pollFirst();
            }
            if (window.size() >= maxRequests) {
                throw new DiscoveryValidationException(message);
            }
            window.addLast(now);
        }
    }
}

