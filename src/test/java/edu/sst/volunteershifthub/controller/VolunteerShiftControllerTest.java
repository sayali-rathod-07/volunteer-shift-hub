package edu.sst.volunteershifthub.controller;

import tools.jackson.databind.json.JsonMapper;
import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.service.VolunteerShiftService;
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

@WebMvcTest(VolunteerShiftController.class)
class VolunteerShiftControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private VolunteerShiftService service;

    @Test
    void findAllReturnsOk() throws Exception {
        when(service.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void createReturnsCreatedListing() throws Exception {
        VolunteerShiftCreateRequest request =
                new VolunteerShiftCreateRequest(
                        "Riverside sorting shift",
                        "Saturday 09:00 at the east entrance",
                        Set.of("cleanup"),
                        1L
                );

        VolunteerShiftResponse response =
                new VolunteerShiftResponse(
                        1L,
                        "Riverside sorting shift",
                        "Saturday 09:00 at the east entrance",
                        Set.of("cleanup"),
                        1L
                );

        when(service.create(any(VolunteerShiftCreateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Riverside sorting shift"))
                .andExpect(jsonPath("$.ownerId").value(1));
    }

    @Test
    void createRejectsBlankTitle() throws Exception {
        String request = """
                {
                  "title": "",
                  "description": "Saturday 09:00 at the east entrance",
                  "tags": ["cleanup"],
                  "ownerId": 1
                }
                """;

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }
}
