package com.lloyds.service.impl;

import com.lloyds.service.OtpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;
import java.security.SecureRandom;

@Service
public class OtpServiceImpl implements OtpService {

    private final RedisTemplate<String, String> redisTemplate;

    @Autowired
    public OtpServiceImpl(RedisTemplate<String, String> redisTemplate)
    {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public String generateOtp(String email) {
        SecureRandom secureRandom = new SecureRandom();
        int otp = secureRandom.nextInt(1000000);
        return String.format("%06d", otp);
    }

    @Override
    public void storeOtp(String email, String otp) {
        redisTemplate.opsForValue().set(email, otp, 5, TimeUnit.MINUTES);
    }

    @Override
    public boolean verifyOtp(String email, String otp) {
        String storedOtp = redisTemplate.opsForValue().get(email);
        return storedOtp != null && storedOtp.equals(otp);
    }
}

