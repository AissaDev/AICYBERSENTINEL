package org.aicybersentinel.security;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import org.aicybersentinel.agent.Agent;
import org.aicybersentinel.agent.AgentRepository;
import org.aicybersentinel.agent.AgentStatus;
import org.aicybersentinel.common.ApiException;
import org.aicybersentinel.event.RequestNonce;
import org.aicybersentinel.event.RequestNonceRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgentRequestAuthenticator {
    private static final String REQUEST_PREFIX = "AICyberSentinel-Request-v1";
    private static final int MAX_REQUEST_BYTES = 16 * 1024;

    private final AgentRepository agents;
    private final RequestNonceRepository nonces;
    private final long maxClockSkewSeconds;

    public AgentRequestAuthenticator(AgentRepository agents, RequestNonceRepository nonces,
                                     @Value("\${aicybersentinel.request.max-clock-skew-seconds:300}")
                                     long maxClockSkewSeconds) {
        if (maxClockSkewSeconds < 1 || maxClockSkewSeconds > 900) {
            throw new IllegalArgumentException("Request clock skew must be between 1 and 900 seconds");
        }
        this.agents = agents;
        this.nonces = nonces;
        this.maxClockSkewSeconds = maxClockSkewSeconds;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void authenticate(String agentId, String timestampHeader, String nonce,
                              String signatureBase64, String method, String path, String rawBody) {
        Agent agent = agents.findById(agentId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Unknown agent identity"));
        if (agent.getStatus() != AgentStatus.ACTIVE) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Agent is not active");
        }

        long timestamp;
        try {
            timestamp = Long.parseLong(timestampHeader);
        } catch (RuntimeException exception) {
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
        if (rawBody == null || rawBody.getBytes(StandardCharsets.UTF_8).length > MAX_REQUEST_BYTES) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "Signed request payload exceeds 16 KiB");
        }
        if (nonces.existsByAgentIdAndNonce(agentId, nonce)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Request nonce has already been used");
        }

        verifySignature(agent, timestamp, nonce, signatureBase64, method, path, rawBody);
        try {
            nonces.saveAndFlush(new RequestNonce(UUID.randomUUID().toString(), agentId, nonce, Instant.now()));
        } catch (DataIntegrityViolationException exception) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Request nonce has already been used");
        }
    }

    private void verifySignature(Agent agent, long timestamp, String nonce, String signatureBase64,
                                 String method, String path, String rawBody) {
        try {
            String digestHex = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(rawBody.getBytes(StandardCharsets.UTF_8)));
            String canonical = REQUEST_PREFIX + "\n" + agent.getId() + "\n" + timestamp
                    + "\n" + nonce + "\n" + method.toUpperCase(Locale.ROOT)
                    + "\n" + path + "\n" + digestHex;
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
