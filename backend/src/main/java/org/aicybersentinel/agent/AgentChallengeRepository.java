package org.aicybersentinel.agent;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentChallengeRepository extends JpaRepository<AgentChallenge, String> {
    Optional<AgentChallenge> findTopByAgentIdAndConsumedFalseOrderByExpiresAtDesc(String agentId);
    long deleteByExpiresAtBefore(java.time.Instant cutoff);
}
