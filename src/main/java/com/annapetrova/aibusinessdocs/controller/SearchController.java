package com.annapetrova.aibusinessdocs.controller;

import com.annapetrova.aibusinessdocs.service.SemanticSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SemanticSearchService semanticSearchService;

    public SearchController(
            SemanticSearchService semanticSearchService) {

        this.semanticSearchService = semanticSearchService;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> search(
            @RequestParam Long documentId,
            @RequestParam String question) {

        List<Map<String, Object>> results =
                semanticSearchService.search(
                        documentId,
                        question
                );

        return ResponseEntity.ok(results);
    }
}
