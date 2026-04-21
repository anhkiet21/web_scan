package com.project.webscanvuln.auth.service;

import java.util.Map;

import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;
import java.time.Duration;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;

@Service
public class LoginRateLimitService {
    private Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private static final int MAX_ATTEMPTS = 5;

    public Bucket creatNewBucket() {
        Refill refill = Refill.greedy(MAX_ATTEMPTS, Duration.ofMinutes(15));
        Bandwidth limit = Bandwidth.classic(MAX_ATTEMPTS, refill);
        return Bucket.builder().addLimit(limit).build();
    }

    public boolean isBlocked(String key) {
        Bucket bucket = buckets.computeIfAbsent(key, k -> creatNewBucket());
        return bucket.getAvailableTokens() <= 0;
    }

    public boolean consumeOnFailedAttempt(String key) {
        Bucket bucket = buckets.computeIfAbsent(key, k -> creatNewBucket());
        return !bucket.tryConsume(1);
    }

    public void clearAttempts(String key) {
        if (key == null || key.isBlank()) {
            return;
        }
        buckets.remove(key);
    }
}
