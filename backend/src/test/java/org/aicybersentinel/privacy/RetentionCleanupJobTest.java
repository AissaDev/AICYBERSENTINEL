package org.aicybersentinel.privacy;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

import java.time.Instant;
import org.aicybersentinel.agent.AgentChallengeRepository;
import org.aicybersentinel.alert.SecurityAlertRepository;
import org.aicybersentinel.audit.AuditEventRepository;
import org.aicybersentinel.event.RequestNonceRepository;
import org.aicybersentinel.event.SecurityEventRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

class RetentionCleanupJobTest {
    @Test
    void deletesAlertsBeforeTheirEvidenceEvents() {
        AgentChallengeRepository challenges = mock(AgentChallengeRepository.class);
        RequestNonceRepository nonces = mock(RequestNonceRepository.class);
        SecurityEventRepository events = mock(SecurityEventRepository.class);
        AuditEventRepository auditEvents = mock(AuditEventRepository.class);
        SecurityAlertRepository alerts = mock(SecurityAlertRepository.class);

        RetentionCleanupJob job = new RetentionCleanupJob(
                challenges, nonces, events, auditEvents, alerts, 90, 1, 1, 365, 90);

        job.cleanupExpiredRecords();

        InOrder deletionOrder = inOrder(alerts, events);
        deletionOrder.verify(alerts).deleteByCreatedAtBefore(any(Instant.class));
        deletionOrder.verify(events).deleteByReceivedAtBefore(any(Instant.class));
    }

    @Test
    void rejectsAlertRetentionLongerThanEvidenceRetention() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new RetentionCleanupJob(
                mock(AgentChallengeRepository.class),
                mock(RequestNonceRepository.class),
                mock(SecurityEventRepository.class),
                mock(AuditEventRepository.class),
                mock(SecurityAlertRepository.class),
                90, 1, 1, 365, 365))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("alert retention");
    }
}
