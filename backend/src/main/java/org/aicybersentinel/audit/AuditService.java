package org.aicybersentinel.audit;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    private final AuditEventRepository repository;

    public AuditService(AuditEventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void record(String agentId, String action, String actorType) {
        repository.save(new AuditEvent(UUID.randomUUID().toString(), agentId, action, actorType, Instant.now()));
    }

    @Transactional(readOnly = true)
    public List<AuditEventResponse> findForAgent(String agentId) {
        return repository.findTop100ByAgentIdOrderByOccurredAtDesc(agentId).stream()
                .map(event -> new AuditEventResponse(event.getId(), event.getAgentId(),
                        event.getAction(), event.getActorType(), event.getOccurredAt()))
                .toList();
    }
}
