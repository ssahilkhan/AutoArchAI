package com.autoarchai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentUploadResponse {

    private UUID documentId;
    private UUID projectId;
    private String originalFilename;
    private String fileExtension;
    private long fileSize;
    private String checksumSha256;
    private int versionNumber;
    private String status;

}
