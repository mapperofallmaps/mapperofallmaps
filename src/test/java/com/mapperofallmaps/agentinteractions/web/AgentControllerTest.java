package com.mapperofallmaps.agentinteractions.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mapperofallmaps.agentinteractions.web.dto.AgentRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AgentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createGetUpdateAndDeleteAgent() throws Exception {
        AgentRequest createRequest = new AgentRequest("Jane Doe", "jane.doe@example.com", "555-0100");

        String createResponse = mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Jane Doe"))
                .andExpect(jsonPath("$.email").value("jane.doe@example.com"))
                .andReturn().getResponse().getContentAsString();

        Long agentId = objectMapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(get("/api/agents/{id}", agentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Jane Doe"));

        AgentRequest updateRequest = new AgentRequest("Jane Smith", "jane.smith@example.com", "555-0101");
        mockMvc.perform(put("/api/agents/{id}", agentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Jane Smith"))
                .andExpect(jsonPath("$.email").value("jane.smith@example.com"));

        mockMvc.perform(delete("/api/agents/{id}", agentId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/agents/{id}", agentId))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidAgent() throws Exception {
        AgentRequest invalid = new AgentRequest("", "not-an-email", null);

        mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsDuplicateEmail() throws Exception {
        AgentRequest request = new AgentRequest("Dup One", "dup@example.com", null);
        mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        AgentRequest duplicate = new AgentRequest("Dup Two", "dup@example.com", null);
        mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict());
    }
}
