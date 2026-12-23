package com.annapetrova.aibusinessdocs.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@Service
public class RateLimitService {

    private static final long WINDOW_MS = 60_000;

    private final Map<String, Window> windows = new HashMap<>();

    private static class Window {
        long start;
        int count;

        Window(long start) {
            this.start = start;
        }
    }

    public void checkLimit(String username) {
        check("chat:" + username, 5);
    }

    public void checkUploadLimit(String username) {
        check("upload:" + username, 2);
    }

    private synchronized void check(String key, int maxRequests) {

        long now = System.currentTimeMillis();

        Window window = windows.computeIfAbsent(
                key, ignored -> new Window(now)
        );

        if (now - window.start >= WINDOW_MS) {
            window.start = now;
            window.count = 0;
        }

        if (window.count >= maxRequests) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Request limit exceeded. Try again in a minute."
            );
        }

        window.count++;
    }
}