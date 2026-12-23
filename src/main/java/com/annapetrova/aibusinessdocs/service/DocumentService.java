package com.annapetrova.aibusinessdocs.service;

import com.annapetrova.aibusinessdocs.model.Document;
import com.annapetrova.aibusinessdocs.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.annapetrova.aibusinessdocs.exception.DocumentNotFoundException;
import com.annapetrova.aibusinessdocs.repository.DocumentChunkRepository;
import org.springframework.transaction.annotation.Transactional;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final Path uploadDirectory;
    private final DocumentChunkRepository documentChunkRepository;
    private static final int MAX_PDF_PAGES = 10;

    public DocumentService(
            DocumentRepository documentRepository,
            @Value("${app.upload.dir}") String uploadDir, DocumentChunkRepository documentChunkRepository) {

        this.documentRepository = documentRepository;
        this.uploadDirectory = Paths.get(uploadDir);
        this.documentChunkRepository = documentChunkRepository;
    }

    public Document uploadDocument(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty.");
        }

        if (!"application/pdf".equalsIgnoreCase(file.getContentType())) {
            throw new IllegalArgumentException("Only PDF files are allowed.");
        }

        validatePdfPages(file);

        Files.createDirectories(uploadDirectory);

        String originalFileName = file.getOriginalFilename();

        String storedFileName =
                UUID.randomUUID() + ".pdf";

        Path destination =
                uploadDirectory.resolve(storedFileName);

        Files.copy(
                file.getInputStream(),
                destination
        );

        Document document = new Document(
                originalFileName,
                storedFileName,
                file.getContentType(),
                file.getSize(),
                LocalDateTime.now(),
                "UPLOADED"
        );

        return documentRepository.save(document);
    }

    public Document getDocumentById(Long id) {

        return documentRepository
                .findById(id)
                .orElseThrow(
                        () -> new DocumentNotFoundException(id)
                );
    }

    public Document updateStatus(
            Document document,
            String status) {

        document.setStatus(status);

        return documentRepository.save(document);
    }

    public List<Document> getAllDocuments() {

        return documentRepository.findAll();
    }

    @Transactional
    public void deleteDocument(Long id) throws IOException {

        Document document =
                getDocumentById(id);

        documentChunkRepository
                .deleteByDocumentId(id);

        Path filePath =
                uploadDirectory.resolve(
                        document.getStoredFileName()
                );

        Files.deleteIfExists(filePath);

        documentRepository.delete(document);
    }

    private void validatePdfPages(MultipartFile file) {

        try (PDDocument pdf = Loader.loadPDF(file.getBytes())) {

            if (pdf.isEncrypted()) {
                throw new IllegalArgumentException(
                        "Encrypted PDFs are not supported."
                );
            }

            int pageCount = pdf.getNumberOfPages();

            if (pageCount < 1 || pageCount > MAX_PDF_PAGES) {
                throw new IllegalArgumentException(
                        "PDF must contain between 1 and "
                                + MAX_PDF_PAGES + " pages."
                );
            }

        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Invalid or unreadable PDF file.",
                    exception
            );
        }
    }
}