# Agent Registry Backend

The v0.1 reference backend is a Java 21 / Spring Boot service. It provides agent registration, Ed25519 proof of possession, lifecycle administration, and signed security-event intake.

## Requirements

- Java 21
- Maven 3.9+
- Docker with Docker Compose

## Run locally

From the repository root:

1. Start PostgreSQL: docker compose up -d postgres
2. Set an administrative API key in your shell. Example: export AICYSENTINEL_ADMIN_API_KEY='replace-with-a-long-random-secret'
3. Start the API: mvn -f backend/pom.xml spring-boot:run

The API listens on port 8080. The database is configured through standard Spring datasource environment variables in deployment; local defaults are documented in the root compose file and must not be reused in production.

## Verify the service

- Health: GET /actuator/health
- Register an agent: POST /api/v1/agents
- Verify key possession: POST /api/v1/agents/{agentId}/verify
- Read identity metadata: GET /api/v1/agents/{agentId}
- Change lifecycle state: PATCH /api/v1/admin/agents/{agentId}/status
- Submit security event: POST /api/v1/events

## Registration proof

The registration request includes an Ed25519 public key in Base64-encoded X.509 SubjectPublicKeyInfo format. The server creates a PENDING identity and a random, short-lived challenge. It returns a signingMessage string. The agent operator signs the exact UTF-8 bytes of that string using the corresponding private key and submits the Base64-encoded signature to the verification endpoint.

The server never receives or stores the private key. A challenge is single-use and expires after the configured TTL.

## Signed event request

The agent sends these headers:

- X-Agent-Id: registered agent identifier
- X-Agent-Timestamp: Unix timestamp in milliseconds
- X-Agent-Nonce: unique random URL-safe nonce, 16–128 characters
- X-Agent-Signature: Base64-encoded Ed25519 signature

The signature covers this exact UTF-8 canonical message, with one LF newline between fields and no trailing newline:

AICyberSentinel-Request-v1
{agentId}
{timestampMillis}
{nonce}
POST
/api/v1/events
{sha256HexOfExactRawUtf8RequestBody}

The body is the exact JSON byte sequence sent on the wire. The server rejects stale timestamps, repeated nonces, invalid signatures, non-active identities, and payloads larger than 16 KiB. Keep event data minimal; prompts and model outputs are not part of the v0.1 event schema.

## Administration

Lifecycle changes require the X-Admin-Key header and the AICYSENTINEL_ADMIN_API_KEY environment variable. If no key is configured, the administrative API returns 503. Use a high-entropy secret, a secret manager, TLS, restricted network access, and rotation procedures in any non-local deployment.

## Tests

Run: mvn -B -ntp -f backend/pom.xml clean verify

Integration tests use an isolated H2 database. Production-like deployments should be tested against PostgreSQL as part of release validation.

## Preview limitations

This service is an early reference implementation. It does not provide global federation, a production gateway, a full SOC/SIEM, automatic threat attribution, or a GDPR compliance guarantee. Review the threat model and deployment requirements before use.
