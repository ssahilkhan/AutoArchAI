package com.autoarchai.dto;

import com.autoarchai.entity.ProcessingStatus;
import com.autoarchai.entity.UploadStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {

    private UUID id;
    private UUID projectId;
    private String originalFilename;
    private String fileExtension;
    private String mimeType;
    private Long fileSize;
    private UploadStatus uploadStatus;
    private Integer currentVersion;
    private String checksumSha256;
    private DocumentMetadataDto metadata;
    private List<DocumentVersionDto> versions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocumentMetadataDto {
        private Integer pageCount;
        private Integer wordCount;
        private Integer characterCount;
        private Integer lineCount;
        private Integer paragraphCount;
        private String language;
        private String encoding;
        private ProcessingStatus processingStatus;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocumentVersionDto {
        private Integer versionNumber;
        private Long fileSize;
        private String checksumSha256;
        private UUID uploadedBy;
        private LocalDateTime uploadedAt;
    }

}
