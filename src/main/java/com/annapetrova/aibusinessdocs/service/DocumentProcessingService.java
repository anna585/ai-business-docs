package com.annapetrova.aibusinessdocs.service;

import com.annapetrova.aibusinessdocs.dto.PageChunk;
import com.annapetrova.aibusinessdocs.dto.PdfPage;
import com.annapetrova.aibusinessdocs.model.Document;
import com.annapetrova.aibusinessdocs.model.DocumentChunk;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class DocumentProcessingService {

    private final PdfTextExtractorService pdfTextExtractorService;
    private final TextChunkingService textChunkingService;
    private final DocumentChunkService documentChunkService;
    private final EmbeddingService embeddingService;

    public DocumentProcessingService(
            PdfTextExtractorService pdfTextExtractorService,
            TextChunkingService textChunkingService,
            DocumentChunkService documentChunkService,
            EmbeddingService embeddingService) {

        this.pdfTextExtractorService =
                pdfTextExtractorService;

        this.textChunkingService =
                textChunkingService;

        this.documentChunkService =
                documentChunkService;

        this.embeddingService =
                embeddingService;
    }

    public ProcessingResult processAndEmbed(
            Document document) throws IOException {

        Path pdfPath =
                Paths.get(
                        "uploads",
                        document.getStoredFileName()
                );

        List<PdfPage> pages =
                pdfTextExtractorService.extractPages(
                        pdfPath
                );

        List<PageChunk> pageChunks =
                textChunkingService.splitPagesIntoChunks(
                        pages
                );

        List<DocumentChunk> savedChunks =
                documentChunkService.savePageChunks(
                        document,
                        pageChunks
                );

        int embeddedCount =
                embeddingService.embedMissingChunks(
                        document.getId()
                );

        return new ProcessingResult(
                pages.size(),
                savedChunks.size(),
                embeddedCount
        );
    }

    public record ProcessingResult(
            int pageCount,
            int chunkCount,
            int embeddedCount
    ) {
    }
}