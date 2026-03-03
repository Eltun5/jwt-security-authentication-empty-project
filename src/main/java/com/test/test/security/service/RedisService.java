package com.test.test.security.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {
    private final RedisTemplate<String, String> redisTemplate;

    public void saveContent(String header, String header2, String content, Long expireIn) {
        String key = header + header2;
        redisTemplate.opsForValue().set(key, content, expireIn, TimeUnit.MILLISECONDS);
        log.info("RedisService saveContent.");
    }

    public String getContent(String header, String header2) {
        String key = header + header2;
        return redisTemplate.opsForValue().get(key);
    }

    public void deleteContent(String header, String header2) {
        redisTemplate.delete(header + header2);
        log.info("RedisService deleteContent.");
    }
}
