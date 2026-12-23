package com.annapetrova.aibusinessdocs.controller;

import com.annapetrova.aibusinessdocs.dto.PageChunk;
import com.annapetrova.aibusinessdocs.dto.PdfPage;
import com.annapetrova.aibusinessdocs.model.DocumentChunk;
import com.annapetrova.aibusinessdocs.service.*;
import com.annapetrova.aibusinessdocs.model.Document;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.annapetrova.aibusinessdocs.service.AsyncDocumentProcessingService;
import com.annapetrova.aibusinessdocs.service.RateLimitService;
import java.security.Principal;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final PdfTextExtractorService pdfTextExtractorService;
    private final TextChunkingService textChunkingService;
    private final DocumentChunkService documentChunkService;
    private final DocumentProcessingService documentProcessingService;
    private final AsyncDocumentProcessingService asyncDocumentProcessingService;
    private final RateLimitService rateLimitService;

    public DocumentController(
            DocumentService documentService,
            PdfTextExtractorService pdfTextExtractorService, TextChunkingService textChunkingService, DocumentChunkService documentChunkService, DocumentProcessingService documentProcessingService, AsyncDocumentProcessingService asyncDocumentProcessingService, RateLimitService rateLimitService) {

        this.documentService = documentService;
        this.pdfTextExtractorService = pdfTextExtractorService;
        this.textChunkingService = textChunkingService;
        this.documentChunkService = documentChunkService;
        this.documentProcessingService = documentProcessingService;
        this.asyncDocumentProcessingService = asyncDocumentProcessingService;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            Principal principal) throws IOException {

        rateLimitService.checkUploadLimit(principal.getName());

        Document document =
                documentService.uploadDocument(file);

        asyncDocumentProcessingService
                .processDocument(document);

        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(
                        Map.of(
                                "documentId", document.getId(),
                                "fileName", document.getOriginalFileName(),
                                "status", "PROCESSING"
                        )
                );
    }

    @GetMapping("/{id}/text")
    public ResponseEntity<Map<String, Object>> extractText(
            @PathVariable Long id) throws Exception {

        Document document =
                documentService.getDocumentById(id);

        Path pdfPath = Paths.get(
                "uploads",
                document.getStoredFileName()
        );

        String text =
                pdfTextExtractorService.extractText(pdfPath);

        return ResponseEntity.ok(
                Map.of(
                        "documentId", document.getId(),
                        "fileName", document.getOriginalFileName(),
                        "characterCount", text.length(),
                        "text", text
                )
        );
    }

    @GetMapping("/{id}/chunks")
    public ResponseEntity<Map<String, Object>> getChunks(
            @PathVariable Long id) throws Exception {

        Document document =
                documentService.getDocumentById(id);

        Path pdfPath = Paths.get(
                "uploads",
                document.getStoredFileName()
        );

        String text =
                pdfTextExtractorService.extractText(pdfPath);

        List<String> chunks =
                textChunkingService.splitIntoChunks(text);

        return ResponseEntity.ok(
                Map.of(
                        "documentId", document.getId(),
                        "fileName", document.getOriginalFileName(),
                        "chunkCount", chunks.size(),
                        "firstChunk", chunks.isEmpty() ? "" : chunks.getFirst()
                )
        );
    }

    @PostMapping("/{id}/process")
    public ResponseEntity<Map<String, Object>> processDocument(
            @PathVariable Long id) throws IOException {

        // 1. Find document metadata
        Document document =
                documentService.getDocumentById(id);

        // 2. Locate uploaded PDF
        Path pdfPath =
                Paths.get(
                        "uploads",
                        document.getStoredFileName()
                );

        // 3. Extract PDF page by page
        List<PdfPage> pages =
                pdfTextExtractorService.extractPages(pdfPath);

        // 4. Create chunks while preserving page numbers
        List<PageChunk> pageChunks =
                textChunkingService.splitPagesIntoChunks(pages);

        // 5. Save chunks with page numbers
        List<DocumentChunk> savedChunks =
                documentChunkService.savePageChunks(
                        document,
                        pageChunks
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        Map.of(
                                "documentId", document.getId(),
                                "fileName", document.getOriginalFileName(),
                                "pageCount", pages.size(),
                                "chunkCount", savedChunks.size(),
                                "status", "PROCESSED"
                        )
                );
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> getDocumentStatus(
            @PathVariable Long id) {

        Document document =
                documentService.getDocumentById(id);

        return ResponseEntity.ok(
                Map.of(
                        "documentId", document.getId(),
                        "fileName", document.getOriginalFileName(),
                        "status", document.getStatus()
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllDocuments() {

        List<Map<String, Object>> documents =
                documentService
                        .getAllDocuments()
                        .stream()
                        .map(document -> {

                            Map<String, Object> item =
                                    new LinkedHashMap<>();

                            item.put(
                                    "documentId",
                                    document.getId()
                            );

                            item.put(
                                    "fileName",
                                    document.getOriginalFileName()
                            );

                            item.put(
                                    "status",
                                    document.getStatus()
                            );

                            item.put(
                                    "fileSize",
                                    document.getFileSize()
                            );

                            item.put(
                                    "uploadedAt",
                                    document.getUploadedAt()
                            );

                            return item;
                        })
                        .toList();

        return ResponseEntity.ok(documents);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteDocument(
            @PathVariable Long id) throws IOException {

        documentService.deleteDocument(id);

        return ResponseEntity.ok(
                Map.of(
                        "documentId", id,
                        "status", "DELETED"
                )
        );
    }


}