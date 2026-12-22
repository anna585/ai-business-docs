package com.annapetrova.aibusinessdocs.service;

import com.annapetrova.aibusinessdocs.dto.PageChunk;
import com.annapetrova.aibusinessdocs.dto.PdfPage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TextChunkingService {

    private static final int CHUNK_SIZE = 1500;
    private static final int CHUNK_OVERLAP = 200;

    public List<String> splitIntoChunks(String text) {

        List<String> chunks = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return chunks;
        }

        String cleanedText = cleanText(text);

        int start = 0;

        while (start < cleanedText.length()) {

            int end = Math.min(
                    start + CHUNK_SIZE,
                    cleanedText.length()
            );

            String chunk =
                    cleanedText.substring(start, end).trim();

            if (!chunk.isBlank()) {
                chunks.add(chunk);
            }

            if (end == cleanedText.length()) {
                break;
            }

            start = end - CHUNK_OVERLAP;
        }

        return chunks;
    }

    public List<PageChunk> splitPagesIntoChunks(
            List<PdfPage> pages) {

        List<PageChunk> pageChunks =
                new ArrayList<>();

        for (PdfPage page : pages) {

            List<String> chunks =
                    splitIntoChunks(page.text());

            for (String chunk : chunks) {

                pageChunks.add(
                        new PageChunk(
                                page.pageNumber(),
                                chunk
                        )
                );
            }
        }

        return pageChunks;
    }

    private String cleanText(String text) {

        return text
                .replace("\r", "")
                .replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}