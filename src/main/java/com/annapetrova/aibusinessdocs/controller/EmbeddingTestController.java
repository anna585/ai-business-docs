package com.annapetrova.aibusinessdocs.controller;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.web.bind.annotation.*;
import com.annapetrova.aibusinessdocs.service.EmbeddingService;
import org.springframework.context.annotation.Profile;

import java.util.Map;

@RestController
@Profile("local-test")
@RequestMapping("/api/test")
public class EmbeddingTestController {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingService embeddingService;

    public EmbeddingTestController(EmbeddingModel embeddingModel, EmbeddingService embeddingService) {
        this.embeddingModel = embeddingModel;
        this.embeddingService = embeddingService;
    }

    @GetMapping("/embedding")
    public Map<String, Object> testEmbedding() {

        float[] embedding =
                embeddingModel.embed(
                        "How can I create a monthly budget?"
                );

        return Map.of(
                "dimensions", embedding.length,
                "firstValue", embedding[0],
                "status", "SUCCESS"
        );
    }

    @PostMapping("/documents/{documentId}/chunks/{chunkIndex}/embedding")
    public Map<String, Object> embedChunk(
            @PathVariable Long documentId,
            @PathVariable Integer chunkIndex) {

        int dimensions =
                embeddingService.embedSingleChunk(
                        documentId,
                        chunkIndex
                );

        return Map.of(
                "documentId", documentId,
                "chunkIndex", chunkIndex,
                "dimensions", dimensions,
                "status", "EMBEDDED"
        );
    }

    @PostMapping("/documents/{documentId}/embeddings")
    public Map<String, Object> embedDocument(
            @PathVariable Long documentId) {

        int embeddedCount =
                embeddingService.embedMissingChunks(documentId);

        return Map.of(
                "documentId", documentId,
                "embeddedChunks", embeddedCount,
                "status", "COMPLETED"
        );
    }
}
