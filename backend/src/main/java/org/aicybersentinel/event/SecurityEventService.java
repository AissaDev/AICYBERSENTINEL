package org.aicybersentinel.event;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import org.aicybersentinel.agent.Agent;
import org.aicybersentinel.alert.DetectionService;
import org.aicybersentinel.agent.AgentService;
import org.aicybersentinel.common.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SecurityEventService {
    private static final String REQUEST_PREFIX = "AICyberSentinel-Request-v1";
    private static final String EVENT_PATH = "/api/v1/events";
    private final AgentService agentService;
    private final RequestNonceRepository nonces;
    private final SecurityEventRepository events;
    private final DetectionService detectionService;
    private final long maxClockSkewSeconds;

    public SecurityEventService(AgentService agentService, RequestNonceRepository nonces,
                                SecurityEventRepository events, DetectionService detectionService,
                                @Value("${aicybersentinel.request.max-clock-skew-seconds:300}") long maxClockSkewSeconds) {
        this.agentService = agentService;
        this.nonces = nonces;
        this.events = events;
        this.detectionService = detectionService;
        this.maxClockSkewSeconds = maxClockSkewSeconds;
    }

    @Transactional
    public SecurityEventResponse accept(String agentId, String timestampHeader, String nonce,
                                        String signatureBase64, String rawBody,
                                        SubmitSecurityEventRequest request) {
        Agent agent = agentService.requireActiveAgentWithCapability(agentId, "submit:security-events");
        long timestamp;
        try {
            timestamp = Long.parseLong(timestampHeader);
        } catch (NumberFormatException exception) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid request timestamp");
        }
        long now = Instant.now().toEpochMilli();
        long allowedSkew = maxClockSkewSeconds * 1000L;
        if (timestamp < now - allowedSkew || timestamp > now + allowedSkew) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Request timestamp outside allowed window");
        }
        if (nonce == null || !nonce.matches("[A-Za-z0-9_-]{16,128}")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid request nonce");
        }
        if (rawBody == null || rawBody.getBytes(StandardCharsets.UTF_8).length > 16384) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "Event payload exceeds 16 KiB");
        }
        if (request.occurredAt().isAfter(Instant.now().plusSeconds(300))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Event timestamp is in the future");
        }
        if (nonces.existsByAgentIdAndNonce(agentId, nonce)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Request nonce has already been used");
        }

        verifySignature(agent, timestamp, nonce, rawBody, signatureBase64);
        try {
            nonces.saveAndFlush(new RequestNonce(UUID.randomUUID().toString(), agentId, nonce, Instant.now()));
        } catch (DataIntegrityViolationException exception) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Request nonce has already been used");
        }

        Instant receivedAt = Instant.now();
        SecurityEvent event = events.save(new SecurityEvent(UUID.randomUUID().toString(), agentId,
                request.eventType(), request.occurredAt(), request.severity(),
                request.resourceReference(), receivedAt));
        detectionService.evaluate(event);
        return new SecurityEventResponse(event.getId(), event.getAgentId(), event.getEventType(),
                event.getOccurredAt(), event.getSeverity(), event.getReceivedAt());
    }

    @Transactional(readOnly = true)
    public java.util.List<SecurityEventResponse> findForAgent(String agentId) {
        agentService.get(agentId);
        return events.findTop100ByAgentIdOrderByReceivedAtDesc(agentId).stream()
                .map(event -> new SecurityEventResponse(event.getId(), event.getAgentId(),
                        event.getEventType(), event.getOccurredAt(), event.getSeverity(), event.getReceivedAt()))
                .toList();
    }

    private void verifySignature(Agent agent, long timestamp, String nonce,
                                 String rawBody, String signatureBase64) {
        try {
            byte[] bodyDigest = MessageDigest.getInstance("SHA-256")
                    .digest(rawBody.getBytes(StandardCharsets.UTF_8));
            String digestHex = HexFormat.of().formatHex(bodyDigest);
            String canonical = REQUEST_PREFIX + "\n" + agent.getId() + "\n" + timestamp
                    + "\n" + nonce + "\nPOST\n" + EVENT_PATH + "\n" + digestHex;
            byte[] publicKeyBytes = Base64.getDecoder().decode(agent.getPublicKeyBase64());
            var publicKey = KeyFactory.getInstance("Ed25519")
                    .generatePublic(new X509EncodedKeySpec(publicKeyBytes));
            Signature verifier = Signature.getInstance("Ed25519");
            verifier.initVerify(publicKey);
            verifier.update(canonical.getBytes(StandardCharsets.UTF_8));
            if (!verifier.verify(Base64.getDecoder().decode(signatureBase64))) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid request signature");
            }
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid request signature");
        }
    }
}
