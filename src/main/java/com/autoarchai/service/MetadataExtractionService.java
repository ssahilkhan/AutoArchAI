package com.autoarchai.service;

import com.autoarchai.dto.DocumentResponse.DocumentMetadataDto;
import com.autoarchai.entity.ProcessingStatus;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

@Service
public class MetadataExtractionService {

    private static final Logger log = LoggerFactory.getLogger(MetadataExtractionService.class);

    public DocumentMetadataDto extract(byte[] content, String extension, long fileSize) {
        return switch (extension.toLowerCase()) {
            case "pdf" -> extractPdfMetadata(content, fileSize);
            case "docx" -> extractDocxMetadata(content, fileSize);
            case "txt" -> extractTxtMetadata(content, fileSize);
            default -> DocumentMetadataDto.builder()
                    .processingStatus(ProcessingStatus.FAILED)
                    .build();
        };
    }

    private DocumentMetadataDto extractPdfMetadata(byte[] content, long fileSize) {
        try (PDDocument document = Loader.loadPDF(content)) {
            int pageCount = document.getNumberOfPages();
            String text = extractPdfText(document);
            int wordCount = countWords(text);

            return DocumentMetadataDto.builder()
                    .pageCount(pageCount)
                    .wordCount(wordCount)
                    .characterCount(text.length())
                    .encoding(StandardCharsets.UTF_8.name())
                    .language("en")
                    .processingStatus(ProcessingStatus.COMPLETED)
                    .build();
        } catch (Exception e) {
            log.error("Failed to extract PDF metadata", e);
            return DocumentMetadataDto.builder()
                    .processingStatus(ProcessingStatus.FAILED)
                    .build();
        }
    }

    private String extractPdfText(PDDocument document) throws IOException {
        var stripper = new org.apache.pdfbox.text.PDFTextStripper();
        return stripper.getText(document);
    }

    private DocumentMetadataDto extractDocxMetadata(byte[] content, long fileSize) {
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(content))) {
            int paragraphCount = document.getParagraphs().size();
            StringBuilder fullText = new StringBuilder();
            for (var para : document.getParagraphs()) {
                fullText.append(para.getText()).append("\n");
            }
            String text = fullText.toString();
            int wordCount = countWords(text);

            return DocumentMetadataDto.builder()
                    .paragraphCount(paragraphCount)
                    .wordCount(wordCount)
                    .characterCount(text.length())
                    .encoding(StandardCharsets.UTF_8.name())
                    .language("en")
                    .processingStatus(ProcessingStatus.COMPLETED)
                    .build();
        } catch (Exception e) {
            log.error("Failed to extract DOCX metadata", e);
            return DocumentMetadataDto.builder()
                    .processingStatus(ProcessingStatus.FAILED)
                    .build();
        }
    }

    private DocumentMetadataDto extractTxtMetadata(byte[] content, long fileSize) {
        Charset detectedCharset = detectCharset(content);
        String text = new String(content, detectedCharset);
        int lineCount = countLines(text);
        int wordCount = countWords(text);

        return DocumentMetadataDto.builder()
                .lineCount(lineCount)
                .wordCount(wordCount)
                .characterCount(text.length())
                .encoding(detectedCharset.name())
                .language("en")
                .processingStatus(ProcessingStatus.COMPLETED)
                .build();
    }

    private int countLines(String text) {
        if (text.isEmpty()) {
            return 0;
        }
        String trimmed = text.replaceAll("\\n$", "");
        return trimmed.split("\n", -1).length;
    }

    private int countWords(String text) {
        if (text.isBlank()) {
            return 0;
        }
        return text.split("\\s+").length;
    }

    private Charset detectCharset(byte[] content) {
        String sample = new String(content, StandardCharsets.UTF_8);
        if (sample.contains("\uFFFD")) {
            return StandardCharsets.ISO_8859_1;
        }
        return StandardCharsets.UTF_8;
    }

}
