# Agent Registry Backend

The v0.1 reference backend is a Java 21 / Spring Boot 4.2 service using Spring Framework 7 and Jackson 3. A companion [Python agent SDK](../sdk/python/README.md) implements the client-side key and request-signing contract. It provides agent registration, Ed25519 proof of possession, lifecycle administration, signed security-event intake and queryable audit history.

## Requirements

- Docker with Docker Compose (recommended), or Java 21 and Maven 3.9+.

## Run with Docker Compose

From the repository root, set strong local secrets before starting the stack:

    export POSTGRES_PASSWORD="$(openssl rand -hex 32)"
    export AICYSENTINEL_ADMIN_API_KEY="$(openssl rand -hex 32)"
    docker compose up --build -d

The Compose file refuses to start if either secret is missing. The API and AgentShield console are available at <http://localhost:8080/>. PostgreSQL listens on port 5432; both ports bind to loopback only for local development. Open the console in your browser and connect using the administrator key. Check readiness with:

    curl http://localhost:8080/actuator/health

To stop the stack:

    docker compose down

To remove the local database volume as well, use docker compose down -v. This permanently deletes the local database.

## Run the API from source

1. Set POSTGRES_PASSWORD to a strong local secret and start PostgreSQL: docker compose up -d postgres.
2. Set AICYSENTINEL_ADMIN_API_KEY to a high-entropy secret.
3. Set SPRING_DATASOURCE_PASSWORD to the same POSTGRES_PASSWORD used by Compose.
4. Start the API: mvn -f backend/pom.xml spring-boot:run.

## API endpoints

- AgentShield console: GET /
- Health: GET /actuator/health
- Register an agent: POST /api/v1/agents
- Verify key possession: POST /api/v1/agents/{agentId}/verify
- Read identity metadata: GET /api/v1/agents/{agentId}
- Change lifecycle state: PATCH /api/v1/admin/agents/{agentId}/status
- Grant or replace permissions: PATCH /api/v1/admin/agents/{agentId}/capabilities
- Read lifecycle audit history: GET /api/v1/admin/agents/{agentId}/audit
- Read security event history: GET /api/v1/admin/agents/{agentId}/events
- Read rule-based alerts: GET /api/v1/admin/agents/{agentId}/alerts
- List recent agent inventory: GET /api/v1/admin/agents
- List recent alerts across agents: GET /api/v1/admin/agents/alerts
- Submit security event: POST /api/v1/events
- Request a tool authorization decision using a signed agent request: POST /api/v1/agents/{agentId}/authorize

Administrative endpoints require the X-Admin-Key header. The API returns 503 for admin operations if no key is configured. Newly registered agents receive no granted capabilities. An administrator must explicitly grant submit:security-events before an active agent can submit events; otherwise the API denies the request. Tool calls can use the authorization endpoint with a signed agent request; only explicitly granted capabilities return ALLOW, while denials are recorded as TOOL_ACCESS_DENIED events. The Python `AgentGateway` wrapper checks this decision before invoking a local callable. It is cooperative SDK enforcement, not a network proxy; production systems must enforce at the tool/API boundary and restrict direct egress. To revoke every grant, send an empty array: {"grantedCapabilities":[]}.

## AgentShield console

The console is a minimal, read-only operator interface served by the same backend. To populate it with a verified demo agent and synthetic security alerts, follow the [Python end-to-end demo guide](../sdk/python/examples/README.md). It displays the latest 100 agent identities and latest 100 alerts across agents. The administrator key is held in page memory only and is not stored in browser storage. See the [console guide](../docs/operations/AGENTSHIELD-CONSOLE.md).

## Registration proof

The registration request includes an Ed25519 public key in Base64-encoded X.509 SubjectPublicKeyInfo format. The server creates a PENDING identity and a random, short-lived challenge. It returns a signingMessage string. The agent operator signs the exact UTF-8 bytes of that string using the corresponding private key and submits the Base64-encoded signature to the verification endpoint.

The server never receives or stores the private key. A challenge is single-use and expires after the configured TTL. Verification locks the challenge row while consuming it so two concurrent requests cannot both activate the same pending registration. Registration capabilities are declarations only; they do not grant permission to perform operations. The operator reference is an opaque, self-declared internal identifier and is not included in the public agent response. Proof of possession verifies control of the private key corresponding to the registered public key; it does not independently verify the legal identity of the operator, model provenance or the agent's safety. Use a display name suitable for public disclosure.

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

The event endpoint enforces the 16 KiB limit before MVC parses the body, including requests without a Content-Length header. Unknown JSON properties are rejected so unmodeled content such as prompts cannot silently pass through the event contract. Rule-based detection evaluates high-severity reports, selected suspicious event types, and repeated access denials. Alerts are investigative signals, not proof of malicious intent. See the [v0.1 detection rules](../docs/detection/RULES.md) for thresholds and limitations.

## Tests

Run:

    mvn -B -ntp -f backend/pom.xml clean verify

The suite includes isolated H2 API-flow tests and a PostgreSQL integration test that applies Flyway migrations and validates the Hibernate schema against a real PostgreSQL service. GitHub Actions provisions this service for every backend verification run. To run the PostgreSQL test locally, start the Compose database and set AICYSENTINEL_TEST_POSTGRES_URL, SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME and SPRING_DATASOURCE_PASSWORD before running Maven.

## Deployment security requirements

The Compose configuration is deliberately local-only: API and database ports bind to 127.0.0.1. Do not remove that restriction on a production host without an explicit network design.

For any shared or production deployment:

- Put the API behind a maintained TLS reverse proxy; do not send agent signatures or admin credentials over plain HTTP.
- Keep the administrative API reachable only from a trusted management network or VPN.
- Store secrets in a managed secret store, rotate them, and never put them in source control, images, logs or shell history.
- Apply per-IP and per-agent rate limits to registration, proof verification and event intake at the reverse proxy or WAF. This preview does not include a distributed rate limiter.
- Restrict outbound access, database access and container privileges; configure backups and test restoration.
- Define retention and deletion for database backups and snapshots, not only live tables.
- Review the [threat model](../docs/threat-model/README.md) and [data protection baseline](../docs/privacy/DATA-PROTECTION.md).

## Preview limitations

This service is an early reference implementation. It does not provide global federation, a production gateway, a full SOC/SIEM, automatic threat attribution, distributed rate limiting, or a GDPR compliance guarantee. Review the threat model and deployment requirements before use.

## Retention defaults

A daily UTC cleanup task removes expired proof challenges after the configured grace period, request nonces after 1 day, security events and their linked alerts after 90 days, and audit events after 365 days. Alert retention must not exceed the retention period for source events because each alert references its evidence event. These are initial defaults, not legal retention recommendations. Override the aicybersentinel.retention.* properties to match the deployment's documented purpose and retention policy. Backup copies and database snapshots need their own retention and deletion controls.
