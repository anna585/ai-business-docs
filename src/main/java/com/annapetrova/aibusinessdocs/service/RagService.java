package com.annapetrova.aibusinessdocs.service;

import com.annapetrova.aibusinessdocs.dto.RagResponse;
import com.annapetrova.aibusinessdocs.dto.SourceReference;
import com.annapetrova.aibusinessdocs.model.Document;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RagService {

    private final SemanticSearchService semanticSearchService;
    private final DocumentService documentService;
    private final ChatClient chatClient;
    private final AiRequestBudget aiRequestBudget;

    public RagService(
            SemanticSearchService semanticSearchService,
            DocumentService documentService,
            ChatClient.Builder chatClientBuilder, AiRequestBudget aiRequestBudget) {

        this.semanticSearchService = semanticSearchService;
        this.documentService = documentService;
        this.chatClient = chatClientBuilder.build();
        this.aiRequestBudget = aiRequestBudget;
    }

    public RagResponse ask(
            Long documentId,
            String question) {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException(
                    "Question cannot be empty."
            );
        }

        // 1. Get document metadata
        Document document =
                documentService.getDocumentById(documentId);

        if (!"READY".equals(document.getStatus())) {
            throw new IllegalStateException(
                    "Document is not ready for questions. Current status: "
                            + document.getStatus()
            );
        }

        // 2. Retrieve the most relevant chunks
        List<Map<String, Object>> results =
                semanticSearchService.search(
                        documentId,
                        question
                );

        // 3. Build context for the AI model
        StringBuilder context = new StringBuilder();

        for (Map<String, Object> result : results) {

            context.append("\n--- DOCUMENT CHUNK ---\n");

            context.append("Page: ")
                    .append(result.get("page_number"))
                    .append("\n");

            context.append(result.get("content"))
                    .append("\n");
        }

        // 4. Build structured source references
        List<SourceReference> sources =
                results.stream()
                        .map(result ->
                                new SourceReference(
                                        document.getOriginalFileName(),
                                        result.get("page_number") == null
                                                ? null
                                                : ((Number) result.get("page_number"))
                                                .intValue(),
                                        ((Number) result.get("chunk_index"))
                                                .intValue(),
                                        ((Number) result.get("similarity"))
                                                .doubleValue()
                                )
                        )
                        .toList();

        aiRequestBudget.reserveRequest();
        // 5. Generate grounded answer
        String answer =
                chatClient
                        .prompt()
                        .system("""
                                You are an AI assistant for business documents.

                                Answer the user's question using ONLY the
                                information contained in the provided document
                                context.

                                Rules:
                                - Do not use outside knowledge.
                                - Do not invent information.
                                - If the answer cannot be found in the context,
                                  clearly say that the provided document does not
                                  contain enough information to answer.
                                - Give a clear and concise answer.
                                """)
                        .user("""
                                DOCUMENT CONTEXT:

                                %s

                                USER QUESTION:

                                %s
                                """.formatted(
                                context,
                                question
                        ))
                        .call()
                        .content();

        // 6. Return answer + structured sources
        return new RagResponse(
                answer,
                sources
        );
    }
}