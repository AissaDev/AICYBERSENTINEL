package org.aicybersentinel.event;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecurityEventRepository extends JpaRepository<SecurityEvent, String> {
    List<SecurityEvent> findTop100ByAgentIdOrderByReceivedAtDesc(String agentId);
    long deleteByReceivedAtBefore(java.time.Instant cutoff);
    long countByAgentIdAndEventTypeAndReceivedAtAfter(String agentId, String eventType, java.time.Instant cutoff);
}
