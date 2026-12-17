package com.fincore.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    // 1. CACHE DỮ LIỆU (JSON) VỚI TTL
    public void setCache(String key, Object value, Duration ttl) {
        try {
            String json = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(key, json, ttl);
        } catch (JacksonException e) {
            throw new RuntimeException("Loi serialize JSON khi luu Redis cache", e);
        }
    }

    public <T> Optional<T> getCache(String key, Class<T> clazz) {
        String json = redisTemplate.opsForValue().get(key);
        if (json == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, clazz));
        } catch (JacksonException e) {
            return Optional.empty();
        }
    }

    public void evictCache(String key) {
        redisTemplate.delete(key);
    }

    // 2. BLACKLIST JWT KHI ĐĂNG XUẤT
    public void blacklistToken(String token, long remainingMillis) {
        if (remainingMillis > 0) {
            redisTemplate.opsForValue().set("blacklist:" + token, "REVOKED", Duration.ofMillis(remainingMillis));
        }
    }

    public boolean isTokenBlacklisted(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey("blacklist:" + token));
    }

    // 3. RATE LIMITING (Đếm số lần gọi API trong cửa sổ thời gian)
    public boolean isRateLimited(String key, int maxRequests, Duration window) {
        Long currentCount = redisTemplate.opsForValue().increment(key);
        if (currentCount != null && currentCount == 1) {
            redisTemplate.expire(key, window);
        }
        return currentCount != null && currentCount > maxRequests;
    }
}