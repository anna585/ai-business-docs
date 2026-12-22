package com.annapetrova.aibusinessdocs.exception;

public class DocumentNotFoundException
        extends RuntimeException {

    public DocumentNotFoundException(Long documentId) {
        super(
                "Document not found with id: "
                        + documentId
        );
    }
}
