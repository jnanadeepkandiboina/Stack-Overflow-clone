package com.stackoverflow.clone.ratelimit;

import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RedisRateLimitService {

    private static final int MAX_REQUESTS = 2;
    private static final Duration WINDOW = Duration.ofHours(1);

    private final StringRedisTemplate redisTemplate;

    public RedisRateLimitService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isAllowed(String username) {
        String key = "rate_limit:ask_question:" + username;

        try {
            Long count = redisTemplate.opsForValue().increment(key);

            if (count == 1) {
                redisTemplate.expire(key, WINDOW);
            }

            return count <= MAX_REQUESTS;
        } catch (RedisConnectionFailureException e) {
            // Fallback: If Redis is down, allow the request to proceed
            // Log the error in a real application
            System.err.println("Redis connection failed: " + e.getMessage());
            return true;
        }
    }
}
