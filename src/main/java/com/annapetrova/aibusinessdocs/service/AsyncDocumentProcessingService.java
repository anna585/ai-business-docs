package com.annapetrova.aibusinessdocs.service;

import com.annapetrova.aibusinessdocs.model.Document;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;


@Service
public class AsyncDocumentProcessingService {

    private final DocumentProcessingService documentProcessingService;
    private final DocumentService documentService;

    public AsyncDocumentProcessingService(
            DocumentProcessingService documentProcessingService, DocumentService documentService) {

        this.documentProcessingService = documentProcessingService;
        this.documentService = documentService;
    }

    @Async
    public void processDocument(Document document) {

        try {

            documentService.updateStatus(
                    document,
                    "PROCESSING"
            );

            DocumentProcessingService.ProcessingResult result =
                    documentProcessingService
                            .processAndEmbed(document);

            documentService.updateStatus(
                    document,
                    "READY"
            );

            System.out.println(
                    "Async processing completed for document "
                            + document.getId()
                            + " | pages="
                            + result.pageCount()
                            + " | chunks="
                            + result.chunkCount()
                            + " | embeddings="
                            + result.embeddedCount()
                            + " | status=READY"
            );

        } catch (Exception exception) {

            documentService.updateStatus(
                    document,
                    "FAILED"
            );

            System.err.println(
                    "Async processing failed for document "
                            + document.getId()
                            + ": "
                            + exception.getMessage()
            );
        }
    }
}
