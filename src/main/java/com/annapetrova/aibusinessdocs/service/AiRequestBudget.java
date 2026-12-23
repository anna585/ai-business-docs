package com.annapetrova.aibusinessdocs.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AiRequestBudget {

    private final JdbcTemplate jdbcTemplate;
    private final int maxRequests;

    public AiRequestBudget(
            JdbcTemplate jdbcTemplate,
            @Value("${app.ai.max-requests:100}") int maxRequests) {

        this.jdbcTemplate = jdbcTemplate;
        this.maxRequests = maxRequests;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void reserveRequest() {

        int updated = jdbcTemplate.update(
                """
                UPDATE ai_usage_budget
                SET used_requests = used_requests + 1
                WHERE id = 1
                  AND used_requests < ?
                """,
                maxRequests
        );

        if (updated == 0) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "AI request budget exhausted."
            );
        }
    }

    public int getUsedRequests() {
        return jdbcTemplate.queryForObject(
                "SELECT used_requests FROM ai_usage_budget WHERE id = 1",
                Integer.class
        );
    }
}