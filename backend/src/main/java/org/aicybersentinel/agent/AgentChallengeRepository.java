package org.aicybersentinel.agent;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface AgentChallengeRepository extends JpaRepository<AgentChallenge, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AgentChallenge> findTopByAgentIdAndConsumedFalseOrderByExpiresAtDesc(String agentId);
    long deleteByExpiresAtBefore(java.time.Instant cutoff);
}
