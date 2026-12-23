package com.annapetrova.aibusinessdocs.service;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class SemanticSearchService {

    private final EmbeddingModel embeddingModel;
    private final JdbcTemplate jdbcTemplate;
    private final AiRequestBudget aiRequestBudget;

    public SemanticSearchService(
            EmbeddingModel embeddingModel,
            JdbcTemplate jdbcTemplate, AiRequestBudget aiRequestBudget) {

        this.embeddingModel = embeddingModel;
        this.jdbcTemplate = jdbcTemplate;
        this.aiRequestBudget = aiRequestBudget;
    }

    public List<Map<String, Object>> search(
            Long documentId,
            String question) {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException(
                    "Question cannot be empty."
            );
        }

        aiRequestBudget.reserveRequest();
        // 1. Create an embedding for the user's question
        float[] questionEmbedding =
                embeddingModel.embed(question);

        // 2. Convert the Java float array to pgvector format
        String vector =
                Arrays.toString(questionEmbedding);

        // 3. Find the 5 most semantically similar chunks
        String sql = """
        SELECT
            id,
            document_id,
            chunk_index,
            page_number,
            content,
            1 - (embedding <=> ?::vector) AS similarity
        FROM document_chunks
        WHERE document_id = ?
          AND embedding IS NOT NULL
        ORDER BY embedding <=> ?::vector
        LIMIT 5
        """;

        return jdbcTemplate.queryForList(
                sql,
                vector,
                documentId,
                vector
        );
    }
}