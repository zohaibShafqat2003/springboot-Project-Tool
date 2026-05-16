package com.example.backend.util;

import com.example.backend.exception.RateLimitExceededException;
import io.github.bucket4j.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

public class BandwidthLimiter {
    private final ConcurrentHashMap<String, Bucket> buckets;
    private final long capacity;
    private final Duration duration;

    private BandwidthLimiter(long capacity, Duration duration) {
        this.buckets = new ConcurrentHashMap<>();
        this.capacity = capacity;
        this.duration = duration;
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    public void consumeOrThrow(int tokens) {
        String userId = getCurrentUserId();
        Bucket bucket = buckets.computeIfAbsent(userId, k -> {
            Bandwidth limit = Bandwidth.classic(capacity, Refill.greedy(capacity, duration));
            return Bucket.builder()
                    .addLimit(limit)
                    .build();
        });

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(tokens);
        if (!probe.isConsumed()) {
            throw new RateLimitExceededException("Rate limit exceeded");
        }
    }

    private String getCurrentUserId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        }
        return principal.toString();
    }

    public static class Builder {
        private long capacity = 100;
        private Duration duration = Duration.ofSeconds(60);

        public Builder withLimit(long capacity) {
            this.capacity = capacity;
            return this;
        }

        public Builder withDuration(Duration duration) {
            this.duration = duration;
            return this;
        }

        public BandwidthLimiter build() {
            return new BandwidthLimiter(capacity, duration);
        }
    }
}