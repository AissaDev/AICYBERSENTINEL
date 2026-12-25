package org.aicybersentinel.agent;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import org.aicybersentinel.audit.AuditService;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class AgentServiceTest {
    @Test
    void rejectsAnExpiredProofOfPossessionChallenge() {
        AgentRepository agents = mock(AgentRepository.class);
        AgentChallengeRepository challenges = mock(AgentChallengeRepository.class);
        Agent agent = new Agent(
                "agent-expired-test",
                "expired-challenge-agent",
                "test-operator-reference",
                "unused-public-key",
                "[]",
                Instant.now());
        AgentChallenge expired = new AgentChallenge(
                "challenge-expired-test",
                agent.getId(),
                "expired-nonce",
                Instant.now().minusSeconds(1));
        when(agents.findById(agent.getId())).thenReturn(Optional.of(agent));
        when(challenges.findTopByAgentIdAndConsumedFalseOrderByExpiresAtDesc(agent.getId()))
                .thenReturn(Optional.of(expired));

        AgentService service = new AgentService(
                agents, challenges, mock(JsonMapper.class), mock(AuditService.class), 300);

        assertThatThrownBy(() -> service.verify(agent.getId(), new VerifyAgentRequest("unused-signature")))
                .hasMessageContaining("Challenge expired");
    }
}
