package com.autoarchai.controller;

import com.autoarchai.dto.DocumentResponse;
import com.autoarchai.dto.DocumentUploadResponse;
import com.autoarchai.entity.AccountStatus;
import com.autoarchai.entity.Role;
import com.autoarchai.entity.User;
import com.autoarchai.security.CustomUserDetails;
import com.autoarchai.service.DocumentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DocumentController.class)
@AutoConfigureMockMvc(addFilters = false)
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DocumentService documentService;

    private UUID projectId;
    private UUID documentId;
    private CustomUserDetails userDetails;
    private DocumentUploadResponse uploadResponse;
    private DocumentResponse docResponse;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        User user = User.builder()
                .id(userId)
                .email("doc-test@test.com")
                .firstName("Doc")
                .lastName("Test")
                .password("password")
                .role(Role.ROLE_USER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        userDetails = new CustomUserDetails(user);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));

        uploadResponse = DocumentUploadResponse.builder()
                .documentId(documentId)
                .projectId(projectId)
                .originalFilename("test.pdf")
                .fileExtension("pdf")
                .fileSize(1024L)
                .checksumSha256("abc123")
                .versionNumber(1)
                .status("STORED")
                .build();

        docResponse = DocumentResponse.builder()
                .id(documentId)
                .projectId(projectId)
                .originalFilename("test.pdf")
                .fileExtension("pdf")
                .mimeType("application/pdf")
                .fileSize(1024L)
                .currentVersion(1)
                .checksumSha256("abc123")
                .build();
    }

    @Test
    void uploadDocument_returns201() throws Exception {
        when(documentService.uploadDocument(eq(projectId), any(), any(UUID.class)))
                .thenReturn(uploadResponse);

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.pdf", "application/pdf", "pdf content".getBytes());

        mockMvc.perform(multipart("/api/projects/{projectId}/documents", projectId)
                        .file(file)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.originalFilename").value("test.pdf"));
    }

    @Test
    void getProjectDocuments_returns200() throws Exception {
        when(documentService.getProjectDocuments(projectId, userDetails.getId()))
                .thenReturn(List.of(docResponse));

        mockMvc.perform(get("/api/projects/{projectId}/documents", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].originalFilename").value("test.pdf"));
    }

    @Test
    void getDocument_returns200() throws Exception {
        when(documentService.getDocument(documentId, projectId, userDetails.getId()))
                .thenReturn(docResponse);

        mockMvc.perform(get("/api/projects/{projectId}/documents/{documentId}", projectId, documentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.originalFilename").value("test.pdf"));
    }

    @Test
    void getDocumentVersions_returns200() throws Exception {
        var version = DocumentResponse.DocumentVersionDto.builder()
                .versionNumber(1)
                .fileSize(1024L)
                .checksumSha256("abc123")
                .uploadedBy(userDetails.getId())
                .build();

        when(documentService.getDocumentVersions(documentId, projectId, userDetails.getId()))
                .thenReturn(List.of(version));

        mockMvc.perform(get("/api/projects/{projectId}/documents/{documentId}/versions", projectId, documentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].versionNumber").value(1));
    }

    @Test
    void deleteDocument_returns200() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/projects/{projectId}/documents/{documentId}", projectId, documentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

}
