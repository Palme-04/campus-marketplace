package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public boolean tryConsume(String key) {
        return buckets
            .computeIfAbsent(key, this::newBucket)
            .tryConsume(1);
    }

    private Bucket newBucket(String key) {
        Refill refill = Refill.greedy(3, Duration.ofMinutes(15));
        Bandwidth limit = Bandwidth.classic(3, refill);
        return Bucket.builder()
            .addLimit(limit)
            .build();
    }
}
