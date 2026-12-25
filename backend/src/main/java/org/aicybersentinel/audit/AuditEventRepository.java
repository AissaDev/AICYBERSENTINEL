package org.aicybersentinel.audit;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEventRepository extends JpaRepository<AuditEvent, String> {
    List<AuditEvent> findTop100ByAgentIdOrderByOccurredAtDesc(String agentId);
    long deleteByOccurredAtBefore(java.time.Instant cutoff);
}
