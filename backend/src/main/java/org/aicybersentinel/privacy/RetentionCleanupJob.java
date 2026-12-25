package org.aicybersentinel.privacy;

import java.time.Instant;
import org.aicybersentinel.agent.AgentChallengeRepository;
import org.aicybersentinel.alert.SecurityAlertRepository;
import org.aicybersentinel.audit.AuditEventRepository;
import org.aicybersentinel.event.RequestNonceRepository;
import org.aicybersentinel.event.SecurityEventRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RetentionCleanupJob {
    private final AgentChallengeRepository challenges;
    private final RequestNonceRepository nonces;
    private final SecurityEventRepository events;
    private final AuditEventRepository auditEvents;
    private final SecurityAlertRepository alerts;
    private final long eventRetentionDays;
    private final long nonceRetentionDays;
    private final long challengeRetentionDays;
    private final long auditRetentionDays;
    private final long alertRetentionDays;

    public RetentionCleanupJob(
            AgentChallengeRepository challenges,
            RequestNonceRepository nonces,
            SecurityEventRepository events,
            AuditEventRepository auditEvents,
            SecurityAlertRepository alerts,
            @Value("${aicybersentinel.retention.security-events-days:90}") long eventRetentionDays,
            @Value("${aicybersentinel.retention.request-nonces-days:1}") long nonceRetentionDays,
            @Value("${aicybersentinel.retention.challenges-days:1}") long challengeRetentionDays,
            @Value("${aicybersentinel.retention.audit-events-days:365}") long auditRetentionDays,
            @Value("${aicybersentinel.retention.alerts-days:90}") long alertRetentionDays) {
        if (eventRetentionDays < 1 || nonceRetentionDays < 1 || challengeRetentionDays < 1
                || auditRetentionDays < 1 || alertRetentionDays < 1) {
            throw new IllegalArgumentException("Retention periods must be at least one day");
        }
        if (alertRetentionDays > eventRetentionDays) {
            throw new IllegalArgumentException("alert retention must not exceed security-event evidence retention");
        }
        this.challenges = challenges;
        this.nonces = nonces;
        this.events = events;
        this.auditEvents = auditEvents;
        this.alerts = alerts;
        this.eventRetentionDays = eventRetentionDays;
        this.nonceRetentionDays = nonceRetentionDays;
        this.challengeRetentionDays = challengeRetentionDays;
        this.auditRetentionDays = auditRetentionDays;
        this.alertRetentionDays = alertRetentionDays;
    }

    @Scheduled(cron = "0 15 3 * * *", zone = "UTC")
    @Transactional
    public void cleanupExpiredRecords() {
        Instant now = Instant.now();
        challenges.deleteByExpiresAtBefore(now.minusSeconds(challengeRetentionDays * 86400));
        nonces.deleteByCreatedAtBefore(now.minusSeconds(nonceRetentionDays * 86400));
        // Alerts reference their source events, so remove expired alerts first.
        alerts.deleteByCreatedAtBefore(now.minusSeconds(alertRetentionDays * 86400));
        events.deleteByReceivedAtBefore(now.minusSeconds(eventRetentionDays * 86400));
        auditEvents.deleteByOccurredAtBefore(now.minusSeconds(auditRetentionDays * 86400));
    }
}
