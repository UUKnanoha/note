package com.note.platform.modules.auth.service;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RiskThrottleService {

    private final Map<String, Deque<Long>> windows = new ConcurrentHashMap<>();

    public void check(String actionKey, int maxCount, long windowSeconds) {
        long now = Instant.now().getEpochSecond();
        long threshold = now - windowSeconds;
        Deque<Long> deque = windows.computeIfAbsent(actionKey, ignored -> new ArrayDeque<>());
        synchronized (deque) {
            while (!deque.isEmpty() && deque.peekFirst() < threshold) {
                deque.pollFirst();
            }
            if (deque.size() >= maxCount) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Request rate is too high");
            }
            deque.addLast(now);
        }
    }
}
