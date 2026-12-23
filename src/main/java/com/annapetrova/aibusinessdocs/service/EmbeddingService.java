package com.annapetrova.aibusinessdocs.service;

import com.annapetrova.aibusinessdocs.model.DocumentChunk;
import com.annapetrova.aibusinessdocs.repository.DocumentChunkRepository;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final DocumentChunkRepository documentChunkRepository;
    private final JdbcTemplate jdbcTemplate;
    private final AiRequestBudget aiRequestBudget;

    public EmbeddingService(
            EmbeddingModel embeddingModel,
            DocumentChunkRepository documentChunkRepository,
            JdbcTemplate jdbcTemplate, AiRequestBudget aiRequestBudget) {

        this.embeddingModel = embeddingModel;
        this.documentChunkRepository = documentChunkRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.aiRequestBudget = aiRequestBudget;
    }

    public int embedSingleChunk(
            Long documentId,
            Integer chunkIndex) {

        DocumentChunk chunk = documentChunkRepository
                .findByDocumentIdAndChunkIndex(
                        documentId,
                        chunkIndex
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Chunk not found."
                        )
                );

        aiRequestBudget.reserveRequest();

        float[] embedding =
                embeddingModel.embed(chunk.getContent());

        String vector =
                Arrays.toString(embedding);

        jdbcTemplate.update(
                """
                UPDATE document_chunks
                SET embedding = ?::vector
                WHERE id = ?
                """,
                vector,
                chunk.getId()
        );

        return embedding.length;
    }

    public int embedMissingChunks(Long documentId) {

        List<DocumentChunk> chunks =
                documentChunkRepository
                        .findChunksWithoutEmbedding(documentId);

        int embeddedCount = 0;

        for (DocumentChunk chunk : chunks) {

            aiRequestBudget.reserveRequest();
            float[] embedding =
                    embeddingModel.embed(chunk.getContent());

            String vector =
                    Arrays.toString(embedding);

            jdbcTemplate.update(
                    """
                    UPDATE document_chunks
                    SET embedding = ?::vector
                    WHERE id = ?
                    """,
                    vector,
                    chunk.getId()
            );

            embeddedCount++;

            System.out.println(
                    "Embedded chunk "
                            + chunk.getChunkIndex()
                            + " | "
                            + embeddedCount
                            + "/"
                            + chunks.size()
            );
        }

        return embeddedCount;
    }
}