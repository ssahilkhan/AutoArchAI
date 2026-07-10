package com.autoarchai.controller;

import com.autoarchai.dto.ProjectRequest;
import com.autoarchai.dto.ProjectResponse;
import com.autoarchai.entity.AccountStatus;
import com.autoarchai.entity.ProjectStatus;
import com.autoarchai.entity.Role;
import com.autoarchai.entity.User;
import com.autoarchai.security.CustomUserDetails;
import com.autoarchai.service.ProjectService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProjectService projectService;

    @BeforeEach
    void setUpSecurity() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("test@test.com")
                .firstName("Test")
                .lastName("User")
                .password("password")
                .role(Role.ROLE_USER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        CustomUserDetails userDetails = new CustomUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
    }

    @Test
    void createProject_returns201() throws Exception {
        ProjectRequest request = ProjectRequest.builder()
                .projectName("My Project").projectDescription("A test project").build();

        when(projectService.createProject(any(), any())).thenReturn(ProjectResponse.builder()
                .id(UUID.randomUUID())
                .projectName("My Project")
                .projectDescription("A test project")
                .projectStatus(ProjectStatus.DRAFT)
                .ownerId(UUID.randomUUID())
                .build());

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.projectName").value("My Project"));
    }

    @Test
    void createProject_withBlankName_returns400() throws Exception {
        ProjectRequest request = ProjectRequest.builder()
                .projectName("").projectDescription("Desc").build();

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

}
