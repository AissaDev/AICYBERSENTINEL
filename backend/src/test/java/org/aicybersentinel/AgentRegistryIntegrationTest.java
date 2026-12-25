package org.aicybersentinel;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.Signature;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.aicybersentinel.agent.AgentResponse;
import org.aicybersentinel.agent.AgentStatus;
import org.aicybersentinel.agent.RegisterAgentRequest;
import org.aicybersentinel.agent.RegistrationResponse;
import org.aicybersentinel.agent.VerifyAgentRequest;
import org.aicybersentinel.event.SecurityEventResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:registrytest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "aicybersentinel.admin.api-key=test-admin-key"
})
class AgentRegistryIntegrationTest {
    private static final String BASE = "/api/v1";

    @Autowired
    private RestTestClient restClient;

    private TestHttpClient http;

    @BeforeEach
    void setUpHttpClient() {
        http = new TestHttpClient(restClient);
    }

    @Test
    void registersAgentVerifiesKeyAndAcceptsSignedEventOnce() throws Exception {
        KeyPair keyPair = newEd25519KeyPair();
        RegistrationResponse registration = register(keyPair);
        assertThat(registration.status()).isEqualTo(AgentStatus.PENDING);

        String proof = sign(keyPair, registration.signingMessage());
        ResponseEntity<AgentResponse> verified = http.postForEntity(
                BASE + "/agents/" + registration.agentId() + "/verify",
                new VerifyAgentRequest(proof), AgentResponse.class);

        assertThat(verified.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(verified.getBody()).isNotNull();
        assertThat(verified.getBody().status()).isEqualTo(AgentStatus.ACTIVE);
        assertThat(verified.getBody().toString()).doesNotContain("test-operator");

        String body = "{\"eventType\":\"TOOL_ACCESS_DENIED\",\"occurredAt\":\""
                + Instant.now() + "\",\"severity\":\"HIGH\",\"resourceReference\":\"tool:payments\"}";
        HttpEntity<String> deniedEntity = signedEventEntity(keyPair, registration.agentId(), body);
        ResponseEntity<String> deniedByDefault = http.exchange(
                BASE + "/events", HttpMethod.POST, deniedEntity, String.class);
        assertThat(deniedByDefault.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        ResponseEntity<String> deniedReplay = http.exchange(
                BASE + "/events", HttpMethod.POST, deniedEntity, String.class);
        assertThat(deniedReplay.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        grantEventCapability(registration.agentId());
        HttpEntity<String> acceptedEntity = signedEventEntity(keyPair, registration.agentId(), body);
        ResponseEntity<SecurityEventResponse> accepted = http.exchange(
                BASE + "/events", HttpMethod.POST, acceptedEntity, SecurityEventResponse.class);
        assertThat(accepted.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(accepted.getBody()).isNotNull();
        assertThat(accepted.getBody().eventType()).isEqualTo("TOOL_ACCESS_DENIED");

        HttpHeaders adminHeaders = new HttpHeaders();
        adminHeaders.set("X-Admin-Key", "test-admin-key");
        ResponseEntity<String> history = http.exchange(
                BASE + "/admin/agents/" + registration.agentId() + "/events",
                HttpMethod.GET, new HttpEntity<>(adminHeaders), String.class);
        assertThat(history.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(history.getBody()).contains("TOOL_ACCESS_DENIED");

        ResponseEntity<String> alerts = http.exchange(
                BASE + "/admin/agents/" + registration.agentId() + "/alerts",
                HttpMethod.GET, new HttpEntity<>(adminHeaders), String.class);
        assertThat(alerts.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(alerts.getBody()).contains("HIGH_SEVERITY_EVENT", "TOOL_ACCESS_DENIED");

        ResponseEntity<String> inventory = http.exchange(
                BASE + "/admin/agents", HttpMethod.GET, new HttpEntity<>(adminHeaders), String.class);
        assertThat(inventory.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(inventory.getBody()).contains(registration.agentId(), "test-agent");

        ResponseEntity<String> recentAlerts = http.exchange(
                BASE + "/admin/agents/alerts", HttpMethod.GET,
                new HttpEntity<>(adminHeaders), String.class);
        assertThat(recentAlerts.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(recentAlerts.getBody()).contains("HIGH_SEVERITY_EVENT", "TOOL_ACCESS_DENIED");

        HttpHeaders invalidAdminHeaders = new HttpHeaders();
        invalidAdminHeaders.set("X-Admin-Key", "incorrect-key");
        ResponseEntity<String> deniedInventory = http.exchange(
                BASE + "/admin/agents", HttpMethod.GET,
                new HttpEntity<>(invalidAdminHeaders), String.class);
        assertThat(deniedInventory.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        ResponseEntity<String> replay = http.exchange(
                BASE + "/events", HttpMethod.POST, acceptedEntity, String.class);
        assertThat(replay.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void concurrentProofSubmissionsCanConsumeAChallengeOnlyOnce() throws Exception {
        KeyPair keyPair = newEd25519KeyPair();
        RegistrationResponse registration = register(keyPair);
        VerifyAgentRequest request = new VerifyAgentRequest(sign(keyPair, registration.signingMessage()));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            var verifyCall = (java.util.concurrent.Callable<org.springframework.http.HttpStatusCode>) () -> {
                ready.countDown();
                if (!start.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Concurrent verification did not start");
                }
                return http.postForEntity(
                        BASE + "/agents/" + registration.agentId() + "/verify",
                        request, AgentResponse.class).getStatusCode();
            };

            Future<org.springframework.http.HttpStatusCode> first = executor.submit(verifyCall);
            Future<org.springframework.http.HttpStatusCode> second = executor.submit(verifyCall);
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            assertThat(List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(HttpStatus.OK, HttpStatus.CONFLICT);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void revokedAgentCannotSubmitSecurityEvents() throws Exception {
        KeyPair keyPair = newEd25519KeyPair();
        RegistrationResponse registration = register(keyPair);
        http.postForEntity(BASE + "/agents/" + registration.agentId() + "/verify",
                new VerifyAgentRequest(sign(keyPair, registration.signingMessage())), AgentResponse.class);
        grantEventCapability(registration.agentId());

        HttpHeaders adminHeaders = new HttpHeaders();
        adminHeaders.set("X-Admin-Key", "test-admin-key");
        adminHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> revoke = new HttpEntity<>("{\"status\":\"REVOKED\"}", adminHeaders);
        ResponseEntity<AgentResponse> revoked = http.exchange(
                BASE + "/admin/agents/" + registration.agentId() + "/status",
                HttpMethod.PATCH, revoke, AgentResponse.class);
        assertThat(revoked.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(revoked.getBody()).isNotNull();
        assertThat(revoked.getBody().status()).isEqualTo(AgentStatus.REVOKED);

        String body = "{\"eventType\":\"TOOL_ACCESS_DENIED\",\"occurredAt\":\""
                + Instant.now() + "\",\"severity\":\"HIGH\"}";
        ResponseEntity<String> rejected = http.exchange(
                BASE + "/events", HttpMethod.POST,
                signedEventEntity(keyPair, registration.agentId(), body), String.class);
        assertThat(rejected.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void rejectsInvalidProofOfPossession() throws Exception {
        KeyPair ownerKey = newEd25519KeyPair();
        KeyPair attackerKey = newEd25519KeyPair();
        RegistrationResponse registration = register(ownerKey);

        ResponseEntity<String> response = http.postForEntity(
                BASE + "/agents/" + registration.agentId() + "/verify",
                new VerifyAgentRequest(sign(attackerKey, registration.signingMessage())),
                String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void administratorCanSuspendAnAgentAndSuspendedAgentCannotSubmitEvents() throws Exception {
        KeyPair keyPair = newEd25519KeyPair();
        RegistrationResponse registration = register(keyPair);
        http.postForEntity(BASE + "/agents/" + registration.agentId() + "/verify",
                new VerifyAgentRequest(sign(keyPair, registration.signingMessage())), AgentResponse.class);
        grantEventCapability(registration.agentId());

        HttpHeaders adminHeaders = new HttpHeaders();
        adminHeaders.set("X-Admin-Key", "test-admin-key");
        adminHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> adminRequest = new HttpEntity<>("{\"status\":\"SUSPENDED\"}", adminHeaders);
        ResponseEntity<AgentResponse> suspended = http.exchange(
                BASE + "/admin/agents/" + registration.agentId() + "/status",
                HttpMethod.PATCH, adminRequest, AgentResponse.class);

        assertThat(suspended.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(suspended.getBody()).isNotNull();
        assertThat(suspended.getBody().status()).isEqualTo(AgentStatus.SUSPENDED);

        HttpHeaders auditHeaders = new HttpHeaders();
        auditHeaders.set("X-Admin-Key", "test-admin-key");
        ResponseEntity<String> audit = http.exchange(
                BASE + "/admin/agents/" + registration.agentId() + "/audit",
                HttpMethod.GET, new HttpEntity<>(auditHeaders), String.class);
        assertThat(audit.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(audit.getBody()).contains("AGENT_REGISTERED", "AGENT_VERIFIED", "AGENT_CAPABILITIES_UPDATED", "AGENT_SUSPENDED");

        String body = "{\"eventType\":\"TOOL_ACCESS_DENIED\",\"occurredAt\":\""
                + Instant.now() + "\",\"severity\":\"HIGH\"}";
        long timestamp = System.currentTimeMillis();
        String nonce = UUID.randomUUID().toString().replace("-", "");
        String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(body.getBytes(StandardCharsets.UTF_8)));
        String canonical = "AICyberSentinel-Request-v1\n" + registration.agentId()
                + "\n" + timestamp + "\n" + nonce + "\nPOST\n/api/v1/events\n" + digest;
        HttpHeaders eventHeaders = new HttpHeaders();
        eventHeaders.setContentType(MediaType.APPLICATION_JSON);
        eventHeaders.set("X-Agent-Id", registration.agentId());
        eventHeaders.set("X-Agent-Timestamp", Long.toString(timestamp));
        eventHeaders.set("X-Agent-Nonce", nonce);
        eventHeaders.set("X-Agent-Signature", sign(keyPair, canonical));
        ResponseEntity<String> rejected = http.exchange(BASE + "/events", HttpMethod.POST,
                new HttpEntity<>(body, eventHeaders), String.class);
        assertThat(rejected.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void administratorCanRevokeAllCapabilitiesAndNullEntriesAreRejected() throws Exception {
        RegistrationResponse registration = register(newEd25519KeyPair());
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Admin-Key", "test-admin-key");
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> revokeAll = new HttpEntity<>("{\"grantedCapabilities\":[]}", headers);
        ResponseEntity<String> revoked = http.exchange(
                BASE + "/admin/agents/" + registration.agentId() + "/capabilities",
                HttpMethod.PATCH, revokeAll, String.class);
        assertThat(revoked.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(revoked.getBody()).contains("\"grantedCapabilities\":[]");

        HttpEntity<String> nullGrant = new HttpEntity<>("{\"grantedCapabilities\":[null]}", headers);
        ResponseEntity<String> rejected = http.exchange(
                BASE + "/admin/agents/" + registration.agentId() + "/capabilities",
                HttpMethod.PATCH, nullGrant, String.class);
        assertThat(rejected.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void servesAgentShieldConsoleWithSecurityHeaders() {
        ResponseEntity<String> response = http.getForEntity("/", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("AGENTSHIELD CONSOLE", "admin-key");
        assertThat(response.getHeaders().getFirst("Content-Security-Policy"))
                .contains("frame-ancestors 'none'", "script-src 'self'");
        assertThat(response.getHeaders().getFirst("X-Frame-Options")).isEqualTo("DENY");
        assertThat(response.getHeaders().getFirst("X-Content-Type-Options")).isEqualTo("nosniff");
        assertThat(response.getHeaders().getCacheControl()).contains("no-store");
    }

    @Test
    void rejectsUnknownRegistrationAndEventProperties() throws Exception {
        KeyPair keyPair = newEd25519KeyPair();
        String publicKey = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
        HttpHeaders jsonHeaders = new HttpHeaders();
        jsonHeaders.setContentType(MediaType.APPLICATION_JSON);

        String registrationWithPrompt = "{\"displayName\":\"test-agent\","
                + "\"operatorReference\":\"test-operator\","
                + "\"publicKeyBase64\":\"" + publicKey + "\","
                + "\"capabilities\":[\"submit:security-events\"],"
                + "\"prompt\":\"this field is not part of the contract\"}";
        ResponseEntity<String> registrationResponse = http.postForEntity(
                BASE + "/agents", new HttpEntity<>(registrationWithPrompt, jsonHeaders), String.class);
        assertThat(registrationResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        String eventWithPrompt = "{\"eventType\":\"TOOL_ACCESS_DENIED\","
                + "\"occurredAt\":\"" + Instant.now() + "\","
                + "\"severity\":\"HIGH\","
                + "\"prompt\":\"this field is not part of the contract\"}";
        HttpHeaders eventHeaders = new HttpHeaders();
        eventHeaders.setContentType(MediaType.APPLICATION_JSON);
        eventHeaders.set("X-Agent-Id", UUID.randomUUID().toString());
        eventHeaders.set("X-Agent-Timestamp", Long.toString(System.currentTimeMillis()));
        eventHeaders.set("X-Agent-Nonce", UUID.randomUUID().toString().replace("-", ""));
        eventHeaders.set("X-Agent-Signature", "not-a-valid-signature");
        ResponseEntity<String> eventResponse = http.exchange(
                BASE + "/events", HttpMethod.POST,
                new HttpEntity<>(eventWithPrompt, eventHeaders), String.class);
        assertThat(eventResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private static final class TestHttpClient {
        private final RestTestClient client;

        private TestHttpClient(RestTestClient client) {
            this.client = client;
        }

        private <T> ResponseEntity<T> postForEntity(String path, Object body, Class<T> responseType) {
            return execute(HttpMethod.POST, path, new HttpEntity<>(body), responseType);
        }

        private <T> ResponseEntity<T> getForEntity(String path, Class<T> responseType) {
            return execute(HttpMethod.GET, path, HttpEntity.EMPTY, responseType);
        }

        private <T> ResponseEntity<T> exchange(String path, HttpMethod method,
                                               HttpEntity<?> entity, Class<T> responseType) {
            return execute(method, path, entity, responseType);
        }

        private <T> ResponseEntity<T> execute(HttpMethod method, String path,
                                              HttpEntity<?> entity, Class<T> responseType) {
            RestTestClient.RequestBodySpec request = client.method(method).uri(path);
            request.headers(headers -> headers.addAll(entity.getHeaders()));
            if (entity.getBody() != null) {
                if (entity.getHeaders().getContentType() == null) {
                    request.contentType(MediaType.APPLICATION_JSON);
                }
                request.body(entity.getBody());
            }
            var result = request.exchange().expectBody(responseType).returnResult();
            return ResponseEntity.status(result.getStatus())
                    .headers(headers -> headers.addAll(result.getResponseHeaders()))
                    .body(result.getResponseBody());
        }
    }


    private HttpEntity<String> signedEventEntity(KeyPair keyPair, String agentId, String body) throws Exception {
        long timestamp = System.currentTimeMillis();
        String nonce = UUID.randomUUID().toString().replace("-", "");
        String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(body.getBytes(StandardCharsets.UTF_8)));
        String canonical = "AICyberSentinel-Request-v1\n" + agentId
                + "\n" + timestamp + "\n" + nonce + "\nPOST\n/api/v1/events\n" + digest;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Agent-Id", agentId);
        headers.set("X-Agent-Timestamp", Long.toString(timestamp));
        headers.set("X-Agent-Nonce", nonce);
        headers.set("X-Agent-Signature", sign(keyPair, canonical));
        return new HttpEntity<>(body, headers);
    }

    private void grantEventCapability(String agentId) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Admin-Key", "test-admin-key");
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(
                "{\"grantedCapabilities\":[\"submit:security-events\"]}", headers);
        ResponseEntity<String> response = http.exchange(
                BASE + "/admin/agents/" + agentId + "/capabilities",
                HttpMethod.PATCH, request, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    private RegistrationResponse register(KeyPair keyPair) {
        RegisterAgentRequest request = new RegisterAgentRequest(
                "test-agent", "test-operator",
                Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()),
                List.of("read:catalog", "submit:security-events"));
        ResponseEntity<RegistrationResponse> response = http.postForEntity(
                BASE + "/agents", request, RegistrationResponse.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        return response.getBody();
    }

    private KeyPair newEd25519KeyPair() throws Exception {
        return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    }

    private String sign(KeyPair keyPair, String message) throws Exception {
        Signature signer = Signature.getInstance("Ed25519");
        signer.initSign(keyPair.getPrivate());
        signer.update(message.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(signer.sign());
    }
}
