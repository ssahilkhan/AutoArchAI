package com.autoarchai.service;

import com.autoarchai.dto.DocumentResponse.DocumentMetadataDto;
import com.autoarchai.entity.ProcessingStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class MetadataExtractionServiceTest {

    private final MetadataExtractionService service = new MetadataExtractionService();

    @Test
    void extractTxtMetadata() {
        byte[] content = "Hello world\nThis is a test.\n".getBytes();
        DocumentMetadataDto meta = service.extract(content, "txt", content.length);

        assertThat(meta.getLineCount()).isEqualTo(2);
        assertThat(meta.getWordCount()).isEqualTo(6);
        assertThat(meta.getCharacterCount()).isEqualTo(28);
        assertThat(meta.getProcessingStatus()).isEqualTo(ProcessingStatus.COMPLETED);
        assertThat(meta.getEncoding()).isEqualTo("UTF-8");
    }

    @Test
    void extractTxtWithEmptyContent() {
        byte[] content = "".getBytes();
        DocumentMetadataDto meta = service.extract(content, "txt", 0);

        assertThat(meta.getLineCount()).isEqualTo(0);
        assertThat(meta.getWordCount()).isEqualTo(0);
        assertThat(meta.getCharacterCount()).isEqualTo(0);
        assertThat(meta.getProcessingStatus()).isEqualTo(ProcessingStatus.COMPLETED);
    }

    @Test
    void extractTxtSingleLine() {
        byte[] content = "Just one line".getBytes();
        DocumentMetadataDto meta = service.extract(content, "txt", content.length);

        assertThat(meta.getLineCount()).isEqualTo(1);
        assertThat(meta.getWordCount()).isEqualTo(3);
    }

    @Test
    void extractPdfMetadata() throws Exception {
        byte[] minimalPdf = createMinimalPdf();
        DocumentMetadataDto meta = service.extract(minimalPdf, "pdf", minimalPdf.length);

        assertThat(meta.getPageCount()).isGreaterThanOrEqualTo(1);
        assertThat(meta.getProcessingStatus()).isEqualTo(ProcessingStatus.COMPLETED);
    }

    @Test
    void extractDocxMetadata() throws Exception {
        byte[] minimalDocx = createMinimalDocx();
        DocumentMetadataDto meta = service.extract(minimalDocx, "docx", minimalDocx.length);

        assertThat(meta.getParagraphCount()).isGreaterThanOrEqualTo(1);
        assertThat(meta.getProcessingStatus()).isEqualTo(ProcessingStatus.COMPLETED);
    }

    @Test
    void handleCorruptedPdf() {
        byte[] corrupted = "not a pdf content".getBytes();
        DocumentMetadataDto meta = service.extract(corrupted, "pdf", corrupted.length);

        assertThat(meta.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
    }

    @Test
    void handleCorruptedDocx() {
        byte[] corrupted = "not a docx content".getBytes();
        DocumentMetadataDto meta = service.extract(corrupted, "docx", corrupted.length);

        assertThat(meta.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
    }

    @Test
    void handleUnknownExtension() {
        byte[] content = "test".getBytes();
        DocumentMetadataDto meta = service.extract(content, "unknown", content.length);

        assertThat(meta.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
    }

    private byte[] createMinimalPdf() throws Exception {
        try (var doc = new org.apache.pdfbox.pdmodel.PDDocument()) {
            doc.addPage(new org.apache.pdfbox.pdmodel.PDPage());
            try (var baos = new java.io.ByteArrayOutputStream()) {
                doc.save(baos);
                return baos.toByteArray();
            }
        }
    }

    private byte[] createMinimalDocx() throws Exception {
        try (var doc = new org.apache.poi.xwpf.usermodel.XWPFDocument()) {
            doc.createParagraph().createRun().setText("Hello");
            try (var baos = new java.io.ByteArrayOutputStream()) {
                doc.write(baos);
                return baos.toByteArray();
            }
        }
    }

}
