package org.aicybersentinel.agent;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import org.aicybersentinel.audit.AuditService;
import org.aicybersentinel.common.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgentService {
    private static final String SIGNING_PREFIX = "AICyberSentinel-Agent-Proof-v1";
    private final AgentRepository agents;
    private final AgentChallengeRepository challenges;
    private final JsonMapper objectMapper;
    private final AuditService auditService;
    private final SecureRandom secureRandom = new SecureRandom();
    private final long challengeTtlSeconds;

    public AgentService(AgentRepository agents, AgentChallengeRepository challenges,
                        JsonMapper objectMapper, AuditService auditService,
                        @Value("${aicybersentinel.challenge.ttl-seconds:300}") long challengeTtlSeconds) {
        this.agents = agents;
        this.challenges = challenges;
        this.objectMapper = objectMapper;
        this.auditService = auditService;
        this.challengeTtlSeconds = challengeTtlSeconds;
    }

    @Transactional
    public RegistrationResponse register(RegisterAgentRequest request) {
        validatePublicKey(request.publicKeyBase64());
        String id = UUID.randomUUID().toString();
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(challengeTtlSeconds);
        byte[] nonceBytes = new byte[32];
        secureRandom.nextBytes(nonceBytes);
        String nonce = Base64.getUrlEncoder().withoutPadding().encodeToString(nonceBytes);
        Agent agent = new Agent(id, request.displayName(), request.operatorReference(),
                request.publicKeyBase64(), writeCapabilities(request.capabilities()), now);
        agents.save(agent);
        challenges.save(new AgentChallenge(UUID.randomUUID().toString(), id, nonce, expiresAt));
        auditService.record(id, "AGENT_REGISTERED", "OPERATOR");
        return new RegistrationResponse(id, agent.getStatus(), nonce, expiresAt,
                signingMessage(id, nonce, expiresAt));
    }

    @Transactional
    public AgentResponse verify(String agentId, VerifyAgentRequest request) {
        Agent agent = findAgent(agentId);
        if (agent.getStatus() != AgentStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "Agent is not awaiting verification");
        }
        AgentChallenge challenge = challenges.findTopByAgentIdAndConsumedFalseOrderByExpiresAtDesc(agentId)
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "No active challenge"));
        if (!challenge.getExpiresAt().isAfter(Instant.now())) {
            throw new ApiException(HttpStatus.GONE, "Challenge expired");
        }
        try {
            PublicKey publicKey = decodePublicKey(agent.getPublicKeyBase64());
            Signature verifier = Signature.getInstance("Ed25519");
            verifier.initVerify(publicKey);
            verifier.update(signingMessage(agentId, challenge.getNonce(), challenge.getExpiresAt())
                    .getBytes(StandardCharsets.UTF_8));
            if (!verifier.verify(Base64.getDecoder().decode(request.signatureBase64()))) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid proof of possession");
            }
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid proof of possession");
        }
        challenge.consume();
        agent.activate();
        auditService.record(agentId, "AGENT_VERIFIED", "AGENT_KEY");
        return toResponse(agent);
    }

    @Transactional(readOnly = true)
    public AgentResponse get(String agentId) {
        return toResponse(findAgent(agentId));
    }

    @Transactional(readOnly = true)
    public List<AgentResponse> findRecent() {
        return agents.findTop100ByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AgentResponse changeStatus(String agentId, AgentStatus status) {
        if (status != AgentStatus.SUSPENDED && status != AgentStatus.REVOKED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only SUSPENDED or REVOKED are permitted");
        }
        Agent agent = findAgent(agentId);
        if (agent.getStatus() == AgentStatus.REVOKED) {
            throw new ApiException(HttpStatus.CONFLICT, "Revoked identities cannot be reactivated");
        }
        agent.setStatus(status);
        auditService.record(agentId, status == AgentStatus.REVOKED ? "AGENT_REVOKED" : "AGENT_SUSPENDED", "ADMIN");
        return toResponse(agent);
    }

    @Transactional
    public AgentCapabilitiesResponse setGrantedCapabilities(String agentId, List<String> grantedCapabilities) {
        Agent agent = findAgent(agentId);
        if (agent.getStatus() == AgentStatus.REVOKED) {
            throw new ApiException(HttpStatus.CONFLICT, "Revoked identities cannot receive capabilities");
        }
        List<String> normalized = grantedCapabilities.stream().distinct().sorted().toList();
        agent.setGrantedCapabilitiesJson(writeCapabilities(normalized));
        auditService.record(agentId, "AGENT_CAPABILITIES_UPDATED", "ADMIN");
        return new AgentCapabilitiesResponse(agentId, normalized);
    }

    @Transactional(readOnly = true)
    public Agent requireActiveAgentWithCapability(String agentId, String requiredCapability) {
        return requireActiveAgentWithCapability(findAgent(agentId), requiredCapability);
    }

    @Transactional(readOnly = true)
    public Agent requireActiveAgentWithCapability(Agent agent, String requiredCapability) {
        if (agent.getStatus() != AgentStatus.ACTIVE) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Agent is not active");
        }
        if (!hasGrantedCapability(agent, requiredCapability)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Agent is not granted the required capability");
        }
        return agent;
    }

    @Transactional(readOnly = true)
    public boolean hasGrantedCapability(String agentId, String capability) {
        Agent agent = findAgent(agentId);
        if (agent.getStatus() != AgentStatus.ACTIVE) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Agent is not active");
        }
        return hasGrantedCapability(agent, capability);
    }

    @Transactional(readOnly = true)
    public boolean hasGrantedCapability(Agent agent, String capability) {
        try {
            List<String> granted = objectMapper.readValue(agent.getGrantedCapabilitiesJson(),
                    new TypeReference<>() { });
            return granted.contains(capability);
        } catch (Exception exception) {
            throw new IllegalStateException("Stored granted capabilities are invalid", exception);
        }
    }

    private Agent findAgent(String id) {
        return agents.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Agent not found"));
    }

    private AgentResponse toResponse(Agent agent) {
        try {
            List<String> capabilities = objectMapper.readValue(agent.getCapabilitiesJson(), new TypeReference<>() { });
            return new AgentResponse(agent.getId(), agent.getDisplayName(),
                    capabilities, agent.getStatus(), agent.getCreatedAt());
        } catch (Exception exception) {
            throw new IllegalStateException("Stored agent capabilities are invalid", exception);
        }
    }

    private String writeCapabilities(List<String> capabilities) {
        try {
            return objectMapper.writeValueAsString(capabilities);
        } catch (JacksonException exception) {
            throw new IllegalStateException("Unable to serialize capabilities", exception);
        }
    }

    private void validatePublicKey(String publicKeyBase64) {
        try {
            decodePublicKey(publicKeyBase64);
        } catch (Exception exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A valid Ed25519 public key is required");
        }
    }

    private PublicKey decodePublicKey(String publicKeyBase64) throws Exception {
        return KeyFactory.getInstance("Ed25519")
                .generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyBase64)));
    }

    private String signingMessage(String agentId, String nonce, Instant expiresAt) {
        return SIGNING_PREFIX + "\n" + agentId + "\n" + nonce + "\n" + expiresAt.toEpochMilli();
    }
}
