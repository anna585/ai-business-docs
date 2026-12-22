package com.annapetrova.aibusinessdocs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AskQuestionRequest(

        @NotNull(message = "Document ID is required.")
        Long documentId,

        @NotBlank(message = "Question cannot be empty.")
        String question

) {
}
