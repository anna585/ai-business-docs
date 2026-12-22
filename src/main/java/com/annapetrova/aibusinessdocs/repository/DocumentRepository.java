package com.annapetrova.aibusinessdocs.repository;

import com.annapetrova.aibusinessdocs.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Long> {
}