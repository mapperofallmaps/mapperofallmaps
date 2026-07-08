package com.mapperofallmaps.agentinteractions.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mapperofallmaps.agentinteractions.domain.CallOutcome;
import com.mapperofallmaps.agentinteractions.web.dto.AgentRequest;
import com.mapperofallmaps.agentinteractions.web.dto.EmailInteractionRequest;
import com.mapperofallmaps.agentinteractions.web.dto.InPersonInteractionRequest;
import com.mapperofallmaps.agentinteractions.web.dto.PhoneInteractionRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class InteractionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Long createAgent(String email) throws Exception {
        AgentRequest request = new AgentRequest("Agent " + email, email, "555-0199");
        String response = mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    void logsEmailPhoneAndInPersonInteractions() throws Exception {
        Long agentId = createAgent("interactions.agent@example.com");

        EmailInteractionRequest emailRequest = new EmailInteractionRequest(
                Instant.parse("2026-07-01T10:00:00Z"), "Sent quote", "client@example.com",
                "agent@example.com", "Your quote");
        mockMvc.perform(post("/api/agents/{id}/interactions/email", agentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emailRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("EMAIL"))
                .andExpect(jsonPath("$.subject").value("Your quote"));

        PhoneInteractionRequest phoneRequest = new PhoneInteractionRequest(
                Instant.parse("2026-07-02T10:00:00Z"), "Follow-up call", "+15550100", 180, CallOutcome.ANSWERED);
        mockMvc.perform(post("/api/agents/{id}/interactions/phone", agentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(phoneRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("PHONE"))
                .andExpect(jsonPath("$.callOutcome").value("ANSWERED"));

        InPersonInteractionRequest inPersonRequest = new InPersonInteractionRequest(
                Instant.parse("2026-07-03T10:00:00Z"), "Office visit", "123 Main St", 45);
        mockMvc.perform(post("/api/agents/{id}/interactions/in-person", agentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inPersonRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("IN_PERSON"))
                .andExpect(jsonPath("$.location").value("123 Main St"));

        mockMvc.perform(get("/api/agents/{id}/interactions", agentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        mockMvc.perform(get("/api/agents/{id}/interactions", agentId).param("type", "PHONE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("PHONE"));
    }

    @Test
    void returnsNotFoundForUnknownAgent() throws Exception {
        EmailInteractionRequest emailRequest = new EmailInteractionRequest(
                Instant.now(), null, "client@example.com", "agent@example.com", "Hi");
        mockMvc.perform(post("/api/agents/{id}/interactions/email", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emailRequest)))
                .andExpect(status().isNotFound());
    }
}
