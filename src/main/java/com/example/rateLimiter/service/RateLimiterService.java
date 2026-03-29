package com.example.rateLimiter.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {
    Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    private final StringRedisTemplate redisTemplate;

    public RateLimiterService(StringRedisTemplate redisTemplate){
        this.redisTemplate = redisTemplate;
    }

    private Bucket createBucket(String ip){
        return Bucket.builder()
                .addLimit(Bandwidth.classic(10, Refill.intervally(10, Duration.ofMinutes(1))))
                .build();
    }

    public Bucket resolveBucket(String ip){
        if(buckets.containsKey(ip))
            return buckets.get(ip);
        Bucket bucket = createBucket(ip);
        buckets.put(ip, bucket);
        return bucket;
    }

    public boolean allowRequest(String key, int limit, int durationSeconds){
        Long count = redisTemplate.opsForValue().increment(key);

        if(count == null) return false;
        if(count == 1)
                redisTemplate.expire(key, Duration.ofSeconds(durationSeconds));

        return count <= limit;
    }
}
