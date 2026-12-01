package com.renovationplanner.backend.floorplan;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class FloorPlanControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsFloorThroughTheRestApi() throws Exception {
        mockMvc.perform(post("/api/floors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"EG\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("EG"))
                .andExpect(jsonPath("$.sortOrder").isNumber());
    }
}
