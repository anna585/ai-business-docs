package com.annapetrova.aibusinessdocs.service;

import com.annapetrova.aibusinessdocs.dto.PageChunk;
import com.annapetrova.aibusinessdocs.model.Document;
import com.annapetrova.aibusinessdocs.model.DocumentChunk;
import com.annapetrova.aibusinessdocs.repository.DocumentChunkRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentChunkService {

    private final DocumentChunkRepository documentChunkRepository;

    public DocumentChunkService(
            DocumentChunkRepository documentChunkRepository) {

        this.documentChunkRepository =
                documentChunkRepository;
    }

    public List<DocumentChunk> saveChunks(
            Document document,
            List<String> chunks) {

        if (documentChunkRepository
                .existsByDocumentId(document.getId())) {

            throw new IllegalStateException(
                    "Document has already been processed."
            );
        }

        List<DocumentChunk> documentChunks =
                new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            DocumentChunk documentChunk =
                    new DocumentChunk(
                            document,
                            i,
                            chunks.get(i)
                    );

            documentChunks.add(documentChunk);
        }

        return documentChunkRepository
                .saveAll(documentChunks);
    }

    public List<DocumentChunk> savePageChunks(
            Document document,
            List<PageChunk> chunks) {

        if (documentChunkRepository
                .existsByDocumentId(document.getId())) {

            throw new IllegalStateException(
                    "Document has already been processed."
            );
        }

        List<DocumentChunk> documentChunks =
                new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            PageChunk pageChunk = chunks.get(i);

            DocumentChunk documentChunk =
                    new DocumentChunk(
                            document,
                            i,
                            pageChunk.pageNumber(),
                            pageChunk.content()
                    );

            documentChunks.add(documentChunk);
        }

        return documentChunkRepository
                .saveAll(documentChunks);
    }
}