# v0.1 Implementation Architecture

**Status:** Proposed implementation baseline

## Initial technology baseline

- Java 21
- Spring Boot 3.5.x
- Maven
- PostgreSQL
- Docker Compose for local development
- JUnit 5 and Testcontainers for integration tests
- OpenAPI 3 for the HTTP contract
- Python 3.10+ SDK using cryptography and requests

This is a pragmatic reference implementation choice, not a mandatory protocol requirement.

## Service boundaries

1. **Registry API:** identity registration, proof-of-possession challenges, lifecycle.
2. **Event intake API:** authenticated security event ingestion and validation.
3. **Policy module:** explicit, testable authorization decisions.
4. **Audit module:** append-oriented security and lifecycle records.
5. **Persistence:** PostgreSQL repositories with schema migrations.

The first release may package these modules in one deployable application to reduce operational complexity. Keep module boundaries explicit so later extraction does not require redesigning the public contract.

## Identity and authentication

- Each registered agent has a logical identity and an Ed25519 public key.
- Operator-declared capabilities are descriptive metadata only; they never grant permission by themselves.
- An administrator assigns a separate, explicit granted-capability set. The default is empty, and protected operations check grants at runtime.
- Private keys are generated and retained by the agent operator; the server must never receive them.
- Registration creates a pending record and a cryptographically random, short-lived challenge.
- The agent signs a canonical challenge statement with its private key.
- The registry verifies the signature against the submitted public key and activates the identity.
- Event submissions use signed requests with timestamp, nonce, method, path, and body digest in the signature input.
- Enforce replay protection and a narrow time window.
- Key rotation and recovery must be explicit; never silently replace an identity's key.

The exact canonical message format, key encoding, signature headers, and error semantics must be specified and tested before claiming interoperability.

## Security boundaries

- No trust based solely on a caller-supplied agent ID.
- No private-key upload or storage.
- No arbitrary command execution or automatic tool access in v0.1.
- Reject unknown, suspended, revoked, stale, malformed, or replayed requests.
- Keep cryptographic verification separate from policy decisions.
- Use vetted cryptographic primitives; do not invent cryptography.

## Operational posture

- Fail closed for protected event-ingestion operations when authentication cannot be verified.
- Health endpoints must not expose secrets, configuration, or sensitive database details.
- Production deployments require TLS, secret management, backups, monitoring, and restricted network access.
