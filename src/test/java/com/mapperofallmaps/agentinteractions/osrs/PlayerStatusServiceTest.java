package com.mapperofallmaps.agentinteractions.osrs;

import com.mapperofallmaps.agentinteractions.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlayerStatusServiceTest {

    private final OsrsHiscoresClient client = mock(OsrsHiscoresClient.class);
    private final OsrsProperties properties = new OsrsProperties();
    private final PlayerStatusService service = new PlayerStatusService(client, properties);

    @Test
    void firstCheckEstablishesBaselineAndIsNotOnline() {
        when(client.fetchOverallExperience("shibalsekk")).thenReturn(Optional.of(1_000L));

        PlayerStatus status = service.check("shibalsekk");

        assertThat(status.online()).isFalse();
        assertThat(status.totalExperience()).isEqualTo(1_000L);
        assertThat(status.experienceGained()).isNull();
        assertThat(status.lastExperienceGainAt()).isNull();
    }

    @Test
    void xpGainMarksPlayerOnline() {
        when(client.fetchOverallExperience("shibalsekk"))
                .thenReturn(Optional.of(1_000L), Optional.of(1_500L));

        service.check("shibalsekk");
        PlayerStatus status = service.check("shibalsekk");

        assertThat(status.online()).isTrue();
        assertThat(status.experienceGained()).isEqualTo(500L);
        assertThat(status.lastExperienceGainAt()).isNotNull();
    }

    @Test
    void noXpGainKeepsPlayerOffline() {
        when(client.fetchOverallExperience("shibalsekk"))
                .thenReturn(Optional.of(1_000L), Optional.of(1_000L));

        service.check("shibalsekk");
        PlayerStatus status = service.check("shibalsekk");

        assertThat(status.online()).isFalse();
        assertThat(status.experienceGained()).isEqualTo(0L);
    }

    @Test
    void lookupIsCaseInsensitiveAndHistoryAccumulates() {
        when(client.fetchOverallExperience("Shibalsekk")).thenReturn(Optional.of(1_000L));
        when(client.fetchOverallExperience("shibalsekk")).thenReturn(Optional.of(1_200L));

        service.check("Shibalsekk");
        service.check("shibalsekk");

        List<PlayerSnapshot> history = service.history("SHIBALSEKK");
        assertThat(history).hasSize(2);
        assertThat(history.get(0).totalExperience()).isEqualTo(1_000L);
        assertThat(history.get(1).totalExperience()).isEqualTo(1_200L);
    }

    @Test
    void unknownPlayerYields404() {
        when(client.fetchOverallExperience("nosuchplayer")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.check("nosuchplayer"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void historySizeIsBounded() {
        properties.setHistorySize(2);
        when(client.fetchOverallExperience("shibalsekk"))
                .thenReturn(Optional.of(1L), Optional.of(2L), Optional.of(3L));

        service.check("shibalsekk");
        service.check("shibalsekk");
        service.check("shibalsekk");

        List<PlayerSnapshot> history = service.history("shibalsekk");
        assertThat(history).hasSize(2);
        assertThat(history.get(0).totalExperience()).isEqualTo(2L);
        assertThat(history.get(1).totalExperience()).isEqualTo(3L);
    }
}
