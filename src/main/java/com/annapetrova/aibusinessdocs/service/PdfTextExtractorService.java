package com.annapetrova.aibusinessdocs.service;

import com.annapetrova.aibusinessdocs.dto.PdfPage;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class PdfTextExtractorService {

    public String extractText(Path pdfPath) throws IOException {

        try (PDDocument document =
                     Loader.loadPDF(pdfPath.toFile())) {

            PDFTextStripper textStripper =
                    new PDFTextStripper();

            return textStripper.getText(document);
        }
    }

    public List<PdfPage> extractPages(
            Path pdfPath) throws IOException {

        List<PdfPage> pages =
                new ArrayList<>();

        try (PDDocument document =
                     Loader.loadPDF(pdfPath.toFile())) {

            PDFTextStripper textStripper =
                    new PDFTextStripper();

            int totalPages =
                    document.getNumberOfPages();

            for (int pageNumber = 1;
                 pageNumber <= totalPages;
                 pageNumber++) {

                textStripper.setStartPage(pageNumber);
                textStripper.setEndPage(pageNumber);

                String text =
                        textStripper.getText(document);

                pages.add(
                        new PdfPage(
                                pageNumber,
                                text
                        )
                );
            }
        }

        return pages;
    }
}