package com.mapperofallmaps.agentinteractions.osrs;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.osrs.poll-enabled=false")
class PlayerStatusControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OsrsHiscoresClient hiscoresClient;

    @Test
    void defaultStatusChecksTrackedPlayer() throws Exception {
        when(hiscoresClient.fetchOverallExperience("shibalsekk")).thenReturn(Optional.of(2_000L));

        mockMvc.perform(get("/api/osrs/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("shibalsekk"))
                .andExpect(jsonPath("$.online").value(false))
                .andExpect(jsonPath("$.totalExperience").value(2_000));
    }

    @Test
    void statusReportsOnlineAfterXpGain() throws Exception {
        when(hiscoresClient.fetchOverallExperience("zezima"))
                .thenReturn(Optional.of(1_000L), Optional.of(1_050L));

        mockMvc.perform(get("/api/osrs/players/{username}/status", "zezima"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.online").value(false));

        mockMvc.perform(get("/api/osrs/players/{username}/status", "zezima"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.online").value(true))
                .andExpect(jsonPath("$.experienceGained").value(50));
    }

    @Test
    void unknownPlayerReturns404() throws Exception {
        when(hiscoresClient.fetchOverallExperience("ghostplayer")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/osrs/players/{username}/status", "ghostplayer"))
                .andExpect(status().isNotFound());
    }

    @Test
    void historyReturnsSnapshots() throws Exception {
        when(hiscoresClient.fetchOverallExperience("lynx")).thenReturn(Optional.of(500L));

        mockMvc.perform(get("/api/osrs/players/{username}/status", "lynx"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/osrs/players/{username}/history", "lynx"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].totalExperience").value(500));
    }
}
