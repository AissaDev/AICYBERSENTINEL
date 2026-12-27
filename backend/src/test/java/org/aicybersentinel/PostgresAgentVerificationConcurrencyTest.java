package org.aicybersentinel;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.aicybersentinel.agent.RegisterAgentRequest;
import org.aicybersentinel.agent.RegistrationResponse;
import org.aicybersentinel.agent.VerifyAgentRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@EnabledIfEnvironmentVariable(named = "AICYSENTINEL_TEST_POSTGRES_URL", matches = ".+")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class PostgresAgentVerificationConcurrencyTest {
    @Autowired
    private RestTestClient restClient;

    @Test
    void onlyOneConcurrentProofSubmissionCanConsumeThePostgresChallenge() throws Exception {
        KeyPair keyPair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        RegisterAgentRequest registrationRequest = new RegisterAgentRequest(
                "postgres-concurrency-test-agent",
                "integration-test-opaque-reference",
                Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()),
                List.of("tools:demo:read"));
        RegistrationResponse registration = post(
                "/api/v1/agents", registrationRequest, RegistrationResponse.class).getBody();
        assertThat(registration).isNotNull();

        String signature = sign(keyPair, registration.signingMessage());
        VerifyAgentRequest verifyRequest = new VerifyAgentRequest(signature);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            var verifyCall = (java.util.concurrent.Callable<HttpStatusCode>) () -> {
                ready.countDown();
                if (!start.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Concurrent verification did not start");
                }
                return post("/api/v1/agents/" + registration.agentId() + "/verify",
                        verifyRequest, String.class).getStatusCode();
            };

            Future<HttpStatusCode> first = executor.submit(verifyCall);
            Future<HttpStatusCode> second = executor.submit(verifyCall);
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            assertThat(List.of(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(HttpStatus.OK, HttpStatus.CONFLICT);
        } finally {
            executor.shutdownNow();
        }
    }

    private <T> org.springframework.http.ResponseEntity<T> post(
            String path, Object body, Class<T> responseType) {
        RestTestClient.RequestBodySpec request = restClient.method(HttpMethod.POST).uri(path);
        request.contentType(MediaType.APPLICATION_JSON);
        request.body(body);
        var result = request.exchange().expectBody(responseType).returnResult();
        return org.springframework.http.ResponseEntity.status(result.getStatus())
                .headers(headers -> headers.addAll(result.getResponseHeaders()))
                .body(result.getResponseBody());
    }

    private String sign(KeyPair keyPair, String message) throws Exception {
        Signature signer = Signature.getInstance("Ed25519");
        signer.initSign(keyPair.getPrivate());
        signer.update(message.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(signer.sign());
    }
}
