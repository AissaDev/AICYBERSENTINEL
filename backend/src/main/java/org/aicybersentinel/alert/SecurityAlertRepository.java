package org.aicybersentinel.alert;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecurityAlertRepository extends JpaRepository<SecurityAlert, String> {
    List<SecurityAlert> findTop100ByAgentIdOrderByCreatedAtDesc(String agentId);
    List<SecurityAlert> findTop100ByOrderByCreatedAtDesc();
    boolean existsByAgentIdAndRuleIdAndCreatedAtAfter(String agentId, String ruleId, Instant cutoff);
    long deleteByCreatedAtBefore(Instant cutoff);
}
