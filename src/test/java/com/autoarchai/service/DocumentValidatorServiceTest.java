package com.autoarchai.service;

import com.autoarchai.exception.InvalidFileException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentValidatorServiceTest {

    private DocumentValidatorService validator;

    @Mock
    private MultipartFile file;

    @BeforeEach
    void setUp() {
        validator = new DocumentValidatorService();
    }

    @Test
    void acceptPdf() {
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(1024L);
        when(file.getOriginalFilename()).thenReturn("document.pdf");
        when(file.getContentType()).thenReturn("application/pdf");

        validator.validate(file);
    }

    @Test
    void acceptDocx() {
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(2048L);
        when(file.getOriginalFilename()).thenReturn("report.docx");
        when(file.getContentType()).thenReturn("application/vnd.openxmlformats-officedocument.wordprocessingml.document");

        validator.validate(file);
    }

    @Test
    void acceptTxt() {
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(512L);
        when(file.getOriginalFilename()).thenReturn("notes.txt");
        when(file.getContentType()).thenReturn("text/plain");

        validator.validate(file);
    }

    @Test
    void rejectExe() {
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(1024L);
        when(file.getOriginalFilename()).thenReturn("virus.exe");

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("not allowed");
    }

    @Test
    void rejectZip() {
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(1024L);
        when(file.getOriginalFilename()).thenReturn("archive.zip");

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("not allowed");
    }

    @Test
    void rejectImage() {
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(1024L);
        when(file.getOriginalFilename()).thenReturn("photo.png");

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("not allowed");
    }

    @Test
    void rejectEmptyFile() {
        when(file.isEmpty()).thenReturn(true);

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void rejectFileWithNoExtension() {
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(1024L);
        when(file.getOriginalFilename()).thenReturn("README");

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("no extension");
    }

    @Test
    void rejectFileExceedingMaxSize() {
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(100 * 1024 * 1024L);

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("exceeds maximum");
    }

    @Test
    void rejectFilenameWithPathTraversal() {
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(1024L);
        when(file.getOriginalFilename()).thenReturn("../../etc/passwd.txt");

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("invalid path");
    }

    @Test
    void getExtension() {
        assertThat(validator.getExtension("file.pdf")).isEqualTo("pdf");
        assertThat(validator.getExtension("archive.TAR.GZ")).isEqualTo("gz");
    }

}
