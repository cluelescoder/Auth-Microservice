package com.lloyds.service.impl;

import com.lloyds.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

@Service
public class TokenServiceImpl implements TokenService {

    private static final long TOKEN_EXPIRATION_TIME = 10; // in minutes

    private final RedisTemplate<String, String> redisTemplate;
    private final Map<String, String> localCache = new ConcurrentHashMap<>();
    private final ScheduledExecutorService executorService = Executors.newScheduledThreadPool(1);
    private final Map<String, Long> localCacheExpiry = new ConcurrentHashMap<>();

    @Autowired
    public TokenServiceImpl(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        startLocalCacheCleanupTask();
    }

    @Override
    public String createPasswordResetToken(String email) {
        String token = UUID.randomUUID().toString();
        try {
            redisTemplate.opsForValue().set(token, email, TOKEN_EXPIRATION_TIME, TimeUnit.MINUTES);
        } catch (Exception e) {

            localCache.put(token, email);
            localCacheExpiry.put(token, System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(TOKEN_EXPIRATION_TIME));
        }
        return token;
    }

    @Override
    public boolean validateToken(String token) {
        try {
            String email = redisTemplate.opsForValue().get(token);
            return email != null && email.contains("@");
        } catch (Exception e) {
            return localCache.containsKey(token) && System.currentTimeMillis() < localCacheExpiry.get(token);
        }
    }

    @Override
    public String getEmailFromToken(String token) {
        try {
            return redisTemplate.opsForValue().get(token);
        } catch (Exception e) {
            return localCache.containsKey(token) && System.currentTimeMillis() < localCacheExpiry.get(token) ? localCache.get(token) : null;
        }
    }

    @Override
    public void deleteToken(String token) {
        try {
            redisTemplate.delete(token);
        } catch (Exception e) {
            localCache.remove(token);
            localCacheExpiry.remove(token);
        }
    }

    public void startLocalCacheCleanupTask() {
        executorService.scheduleAtFixedRate(() -> {
            long currentTime = System.currentTimeMillis();
            localCacheExpiry.entrySet().removeIf(entry -> currentTime > entry.getValue());
            localCache.entrySet().removeIf(entry -> !localCacheExpiry.containsKey(entry.getKey()));
        }, 1, 1, TimeUnit.MINUTES);
    }
}