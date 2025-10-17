package com.lloyds.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class RedisService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final long TTL = 30;
    private final Map<String, Long> localCache = new ConcurrentHashMap<>();

    public void blacklistToken(String jti, String customerId) {
        try {
            redisTemplate.opsForValue().set(jti, customerId, TTL, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.error("Redis is unavailable, storing in local cache: " + e.getMessage());
            localCache.put(jti, System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(TTL));
        }
    }

    public boolean isTokenBlacklisted(String jti) {
        try {
            Boolean isBlacklisted = redisTemplate.hasKey(jti);
            return isBlacklisted != null && isBlacklisted;
        } catch (Exception e) {
            log.error("Redis is unavailable, checking local cache: " + e.getMessage());
            return localCache.containsKey(jti) && localCache.get(jti) > System.currentTimeMillis();
        }
    }
}
