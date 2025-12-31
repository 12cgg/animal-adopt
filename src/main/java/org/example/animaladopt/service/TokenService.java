package org.example.animaladopt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.animaladopt.mapper.UserMapper;
import org.example.animaladopt.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class TokenService {

    private final StringRedisTemplate redis;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;
    private final long ttlSeconds;

    @Autowired
    public TokenService(StringRedisTemplate redis, UserMapper userMapper, ObjectMapper objectMapper,
                        @Value("${app.auth.token-ttl-seconds:604800}") long ttlSeconds) {
        this.redis = redis;
        this.userMapper = userMapper;
        this.objectMapper = objectMapper;
        this.ttlSeconds = ttlSeconds;
    }

    public String createTokenForUser(User user) {
        String token = UUID.randomUUID().toString();
        try {
            if (user != null && user.getId() != null) {
                String key = keyUid(token);
                redis.opsForValue().set(key, String.valueOf(user.getId()), ttlSeconds, TimeUnit.SECONDS);
            } else if (user != null) {
                String key = keyUser(token);
                String json = objectMapper.writeValueAsString(user);
                redis.opsForValue().set(key, json, ttlSeconds, TimeUnit.SECONDS);
            }
            return token;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create token", e);
        }
    }

    public User getUserByToken(String token) {
        if (token == null || token.isBlank()) return null;
        try {
            // 1) try stored full user
            String userJson = redis.opsForValue().get(keyUser(token));
            if (userJson != null) {
                User u = objectMapper.readValue(userJson, User.class);
                return u;
            }
            // 2) try uid mapping
            String uid = redis.opsForValue().get(keyUid(token));
            if (uid != null && !uid.isBlank()) {
                try {
                    Long id = Long.parseLong(uid);
                    User u = userMapper.findById(id);
                    return u;
                } catch (NumberFormatException ignore) {
                }
            }
            // 3) fallback: token itself is numeric id
            if (token.matches("^\\d+$")) {
                Long id = Long.parseLong(token);
                return userMapper.findById(id);
            }
            return null;
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch user by token", e);
        }
    }

    public void deleteToken(String token) {
        if (token == null || token.isBlank()) return;
        try {
            redis.delete(keyUser(token));
            redis.delete(keyUid(token));
        } catch (Exception e) {
            // ignore errors on delete
        }
    }

    public void refreshTokenTtl(String token) {
        if (token == null || token.isBlank()) return;
        try {
            String ku = keyUid(token);
            String kuJson = keyUser(token);
            if (redis.hasKey(ku)) redis.expire(ku, Duration.ofSeconds(ttlSeconds));
            if (redis.hasKey(kuJson)) redis.expire(kuJson, Duration.ofSeconds(ttlSeconds));
        } catch (Exception ignored) {}
    }

    private String keyUid(String token) {
        return "auth:token:" + token + ":uid";
    }
    private String keyUser(String token) {
        return "auth:token:" + token + ":user";
    }
}

