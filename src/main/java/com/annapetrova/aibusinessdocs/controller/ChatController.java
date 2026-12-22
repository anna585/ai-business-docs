package com.annapetrova.aibusinessdocs.controller;

import com.annapetrova.aibusinessdocs.dto.AskQuestionRequest;
import com.annapetrova.aibusinessdocs.dto.RagResponse;
import com.annapetrova.aibusinessdocs.service.RagService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final RagService ragService;

    public ChatController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ask")
    public ResponseEntity<Map<String, Object>> ask(
            @Valid @RequestBody AskQuestionRequest request) {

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