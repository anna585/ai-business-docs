package com.annapetrova.aibusinessdocs.controller;

import com.annapetrova.aibusinessdocs.dto.AskQuestionRequest;
import com.annapetrova.aibusinessdocs.dto.RagResponse;
import com.annapetrova.aibusinessdocs.service.RagService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.annapetrova.aibusinessdocs.service.RateLimitService;
import java.security.Principal;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final RagService ragService;
    private final RateLimitService rateLimitService;

    public ChatController(RagService ragService, RateLimitService rateLimitService) {
        this.ragService = ragService;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping("/ask")
    public ResponseEntity<Map<String, Object>> ask(
            @Valid @RequestBody AskQuestionRequest request,
            Principal principal) {

        rateLimitService.checkLimit(principal.getName());

        RagResponse ragResponse =
                ragService.ask(
                        request.documentId(),
                        request.question()
                );

        return ResponseEntity.ok(
                Map.of(
                        "documentId", request.documentId(),
                        "question", request.question(),
                        "answer", ragResponse.answer(),
                        "sources", ragResponse.sources()
                )
        );
    }
}