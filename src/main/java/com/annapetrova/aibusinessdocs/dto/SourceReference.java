package com.annapetrova.aibusinessdocs.dto;

public record SourceReference(
        String fileName,
        Integer pageNumber,
        Integer chunkIndex,
        Double similarity
) {
}