package edu.sst.volunteershifthub.controller;

import tools.jackson.databind.json.JsonMapper;
import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.service.OrganizerProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrganizerProfileController.class)
class OrganizerProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private OrganizerProfileService service;

    @Test
    void findAllReturnsOk() throws Exception {
        when(service.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void createReturnsCreatedProfile() throws Exception {
        OrganizerProfileCreateRequest request =
                new OrganizerProfileCreateRequest(
                        "River Cleanup Collective",
                        "river-team@example.test",
                        "Organizes riverside cleanups",
                        Set.of("environment")
                );

        OrganizerProfileResponse response =
                new OrganizerProfileResponse(
                        1L,
                        "River Cleanup Collective",
                        "river-team@example.test",
                        "Organizes riverside cleanups",
                        Set.of("environment")
                );

        when(service.create(any(OrganizerProfileCreateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.organizationName")
                        .value("River Cleanup Collective"))
                .andExpect(jsonPath("$.contactEmail")
                        .value("river-team@example.test"));
    }

    @Test
    void createRejectsInvalidEmail() throws Exception {
        String request = """
                {
                  "organizationName": "River Cleanup Collective",
                  "contactEmail": "not-an-email",
                  "mission": "Organizes riverside cleanups",
                  "tags": ["environment"]
                }
                """;

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }
}
