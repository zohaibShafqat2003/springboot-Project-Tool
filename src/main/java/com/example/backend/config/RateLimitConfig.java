package com.example.backend.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class RateLimitConfig {

    @Value("${rate.limit.capacity:100}")
    private long capacity;

    @Value("${rate.limit.duration.minutes:1}")
    private long durationMinutes;

    @Bean
    public Bucket rateLimitBucket() {
        Bandwidth limit = Bandwidth.classic(capacity, Refill.greedy(capacity, Duration.ofMinutes(durationMinutes)));
        return Bucket.builder().addLimit(limit).build();
    }
}