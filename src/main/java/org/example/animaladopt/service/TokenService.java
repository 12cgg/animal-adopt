package org.example.animaladopt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.animaladopt.mapper.SellerMapper;
import org.example.animaladopt.mapper.UserMapper;
import org.example.animaladopt.pojo.Seller;
import org.example.animaladopt.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

@Service
public class TokenService {

    private final StringRedisTemplate redis;
    private final UserMapper userMapper;
    private final SellerMapper sellerMapper;
    private final ObjectMapper objectMapper;
    private final long ttlSeconds;
    private static final Logger logger = Logger.getLogger(TokenService.class.getName());
    private volatile Boolean redisAvailable = null; // Redis 可用性缓存

    @Autowired
    public TokenService(StringRedisTemplate redis, UserMapper userMapper, SellerMapper sellerMapper, ObjectMapper objectMapper,
                        @Value("${app.auth.token-ttl-seconds:604800}") long ttlSeconds) {
        this.redis = redis;
        this.userMapper = userMapper;
        this.sellerMapper = sellerMapper;
        this.objectMapper = objectMapper;
        this.ttlSeconds = ttlSeconds;
    }

    private boolean isRedisAvailable() {
        if (redisAvailable == null) {
            try {
                redis.getConnectionFactory().getConnection().ping();
                redisAvailable = true;
                logger.info("Redis connection successful");
            } catch (Exception e) {
                redisAvailable = false;
                logger.warning("Redis connection failed: " + e.getMessage());
            }
        }
        return redisAvailable;
    }

    private void resetRedisAvailability() {
        redisAvailable = null;
    }

    public String createTokenForUser(User user) {
        String token = UUID.randomUUID().toString();
        try {
            if (isRedisAvailable() && user != null && user.getId() != null) {
                String key = keyUid(token);
                redis.opsForValue().set(key, String.valueOf(user.getId()), ttlSeconds, TimeUnit.SECONDS);
            } else if (isRedisAvailable() && user != null) {
                String key = keyUser(token);
                String json = objectMapper.writeValueAsString(user);
                redis.opsForValue().set(key, json, ttlSeconds, TimeUnit.SECONDS);
            }
            return token;
        } catch (Exception e) {
            logger.warning("Failed to create token in Redis, error: " + e.getMessage());
            resetRedisAvailability(); // 重置可用性状态
            // 如果Redis不可用，仍然返回token，但不存储
            return token;
        }
    }

    public String createTokenForSeller(Seller seller) {
        String token = UUID.randomUUID().toString();
        try {
            if (isRedisAvailable() && seller != null && seller.getId() != null) {
                String key = keySellerId(token);
                redis.opsForValue().set(key, String.valueOf(seller.getId()), ttlSeconds, TimeUnit.SECONDS);
            } else if (isRedisAvailable() && seller != null) {
                String key = keySeller(token);
                String json = objectMapper.writeValueAsString(seller);
                redis.opsForValue().set(key, json, ttlSeconds, TimeUnit.SECONDS);
            }
            return token;
        } catch (Exception e) {
            logger.warning("Failed to create seller token in Redis, error: " + e.getMessage());
            resetRedisAvailability(); // 重置可用性状态
            // 如果Redis不可用，仍然返回token，但不存储
            return token;
        }
    }

    public User getUserByToken(String token) {
        if (token == null || token.isBlank()) return null;
        try {
            if (isRedisAvailable()) {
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
            }
            // 3) fallback: token itself is numeric id
            if (token.matches("^\\d+$")) {
                Long id = Long.parseLong(token);
                return userMapper.findById(id);
            }
            return null;
        } catch (Exception e) {
            logger.warning("Failed to fetch user by token from Redis, error: " + e.getMessage());
            resetRedisAvailability(); // 重置可用性状态
            // 如果Redis不可用，尝试直接从数据库获取
            if (token.matches("^\\d+$")) {
                Long id = Long.parseLong(token);
                return userMapper.findById(id);
            }
            return null;
        }
    }

    public Seller getSellerByToken(String token) {
        if (token == null || token.isBlank()) return null;
        try {
            if (isRedisAvailable()) {
                // 1) try stored full seller
                String sellerJson = redis.opsForValue().get(keySeller(token));
                if (sellerJson != null) {
                    Seller s = objectMapper.readValue(sellerJson, Seller.class);
                    return s;
                }
                // 2) try seller id mapping
                String sid = redis.opsForValue().get(keySellerId(token));
                if (sid != null && !sid.isBlank()) {
                    try {
                        Long id = Long.parseLong(sid);
                        Seller s = sellerMapper.findById(id);
                        return s;
                    } catch (NumberFormatException ignore) {
                    }
                }
            }
            // 3) fallback: token itself is numeric id
            if (token.matches("^\\d+$")) {
                Long id = Long.parseLong(token);
                return sellerMapper.findById(id);
            }
            return null;
        } catch (Exception e) {
            logger.warning("Failed to fetch seller by token from Redis, error: " + e.getMessage());
            resetRedisAvailability(); // 重置可用性状态
            // 如果Redis不可用，尝试直接从数据库获取
            if (token.matches("^\\d+$")) {
                Long id = Long.parseLong(token);
                return sellerMapper.findById(id);
            }
            return null;
        }
    }

    public void deleteToken(String token) {
        if (token == null || token.isBlank()) return;
        try {
            if (isRedisAvailable()) {
                redis.delete(keyUser(token));
                redis.delete(keyUid(token));
                redis.delete(keySeller(token));
                redis.delete(keySellerId(token));
            }
        } catch (Exception e) {
            logger.warning("Failed to delete token from Redis, error: " + e.getMessage());
            resetRedisAvailability(); // 重置可用性状态
            // 忽略Redis错误
        }
    }

    public void refreshTokenTtl(String token) {
        if (token == null || token.isBlank()) return;
        try {
            if (isRedisAvailable()) {
                String ku = keyUid(token);
                String kuJson = keyUser(token);
                String ks = keySellerId(token);
                String ksJson = keySeller(token);
                if (redis.hasKey(ku)) redis.expire(ku, Duration.ofSeconds(ttlSeconds));
                if (redis.hasKey(kuJson)) redis.expire(kuJson, Duration.ofSeconds(ttlSeconds));
                if (redis.hasKey(ks)) redis.expire(ks, Duration.ofSeconds(ttlSeconds));
                if (redis.hasKey(ksJson)) redis.expire(ksJson, Duration.ofSeconds(ttlSeconds));
            }
        } catch (Exception e) {
            logger.warning("Failed to refresh token TTL in Redis, error: " + e.getMessage());
            resetRedisAvailability(); // 重置可用性状态
            // 忽略Redis错误
        }
    }

    private String keyUid(String token) {
        return "auth:token:" + token + ":uid";
    }
    private String keyUser(String token) {
        return "auth:token:" + token + ":user";
    }
    private String keySellerId(String token) {
        return "auth:token:" + token + ":seller_id";
    }
    private String keySeller(String token) {
        return "auth:token:" + token + ":seller";
    }
}