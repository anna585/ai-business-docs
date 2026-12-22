package com.annapetrova.aibusinessdocs.repository;

import com.annapetrova.aibusinessdocs.model.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DocumentChunkRepository
        extends JpaRepository<DocumentChunk, Long> {

    boolean existsByDocumentId(Long documentId);
    void deleteByDocumentId(Long documentId);

    Optional<DocumentChunk>
    findByDocumentIdAndChunkIndex(
            Long documentId,
            Integer chunkIndex
    );

    @Query(
            value = """
                    SELECT *
                    FROM document_chunks
                    WHERE document_id = :documentId
                      AND embedding IS NULL
                    ORDER BY chunk_index
                    """,
            nativeQuery = true
    )
    List<DocumentChunk> findChunksWithoutEmbedding(
            @Param("documentId") Long documentId
    );
}