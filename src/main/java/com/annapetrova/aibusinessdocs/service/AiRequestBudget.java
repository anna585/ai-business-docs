package com.annapetrova.aibusinessdocs.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AiRequestBudget {

    private final int maxRequests;
    private int usedRequests = 0;

    public AiRequestBudget(
            @Value("${app.ai.max-requests:100}") int maxRequests) {
        this.maxRequests = maxRequests;
    }

    public synchronized void reserveRequest() {

        if (usedRequests >= maxRequests) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "AI request budget exhausted."
            );
        }

        usedRequests++;
    }

    public synchronized int getUsedRequests() {
        return usedRequests;
    }
}
