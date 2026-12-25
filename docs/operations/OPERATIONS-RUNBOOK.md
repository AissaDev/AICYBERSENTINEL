# Operations Runbook

**Status:** v0.1.0 preview guidance  
**Scope:** Self-hosted Docker Compose reference deployment

This runbook covers routine operation and recovery of the preview. It is not a production deployment certification. Adapt it to the organization's infrastructure, backup policy, incident process, and legal obligations before shared or production use.

## 1. Deployment boundaries

The supplied Compose file binds the API and PostgreSQL ports to loopback:

- AgentShield console and API: `127.0.0.1:8080`
- PostgreSQL: `127.0.0.1:5432`

Do not remove the loopback binding and expose these ports directly to the internet. For remote access, place the application behind a maintained reverse proxy with TLS, restrict the administrative API to a management network, apply rate limits, and protect secrets with an appropriate secret manager.

The preview uses a shared administrator API key. It is not a multi-user IAM system and does not provide per-user roles or SSO.

## 2. Configuration reference

| Setting | Purpose | Default / requirement |
|---|---|---|
| `POSTGRES_PASSWORD` | PostgreSQL password used by Compose and the API | Required; supply a high-entropy secret |
| `AICYSENTINEL_ADMIN_API_KEY` | Protects administrative endpoints | Required; supply a separate high-entropy secret |
| `SPRING_DATASOURCE_URL` | JDBC URL | `jdbc:postgresql://localhost:5432/aicybersentinel` |
| `SPRING_DATASOURCE_USERNAME` | Database user | `aicybersentinel` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | Must match the Compose PostgreSQL password |
| `server.port` | API and console port | `8080` |
| `aicybersentinel.challenge.ttl-seconds` | Agent proof challenge lifetime | `300` seconds |
| `aicybersentinel.request.max-clock-skew-seconds` | Accepted signed-request clock skew | `300` seconds; allowed range 1–900 |
| `aicybersentinel.retention.security-events-days` | Security-event retention | `90` days |
| `aicybersentinel.retention.alerts-days` | Alert retention | `90` days; cannot exceed event retention |
| `aicybersentinel.retention.request-nonces-days` | Replay nonce retention | `1` day |
| `aicybersentinel.retention.challenges-days` | Expired challenge retention | `1` day |
| `aicybersentinel.retention.audit-events-days` | Audit history retention | `365` days |

Never commit real secrets or production configuration. The example defaults in local properties are for development only; set secrets explicitly for every deployment.

## 3. Routine health checks

Check application health:

```bash
curl --fail http://127.0.0.1:8080/actuator/health
docker compose ps
docker compose logs --tail=200 api
docker compose logs --tail=200 postgres
```

The health endpoint intentionally does not expose detailed component configuration. Investigate application and database logs without copying secrets, authorization headers, private keys, prompts, or customer data into public tickets.

## 4. Backup

Create a PostgreSQL custom-format backup from the repository root:

```bash
mkdir -p backups
docker compose exec -T postgres pg_dump \
  -U aicybersentinel -d aicybersentinel -Fc \
  > "backups/aicybersentinel-$(date -u +%Y%m%dT%H%M%SZ).dump"
```

Protect the backup as sensitive data. Encrypt it at rest and in transit, restrict access, keep it outside the application host, and apply a documented retention schedule. A successful backup command is not proof of recoverability; perform regular restore drills.

## 5. Restore

1. Stop the API so it cannot write during recovery:

```bash
docker compose stop api
```

1. Ensure PostgreSQL is running and restore the chosen backup:

```bash
docker compose up -d postgres
docker compose exec -T postgres pg_restore \
  --clean --if-exists --no-owner --role=aicybersentinel \
  -U aicybersentinel -d aicybersentinel \
  < backups/your-backup.dump
```

1. Start the API and verify health and expected records:

```bash
docker compose up -d api
curl --fail http://127.0.0.1:8080/actuator/health
docker compose logs --tail=200 api
```

Run a controlled application-level verification with a test agent before returning the instance to normal use. Restore drills should use an isolated environment, not overwrite the only production copy.

## 6. Upgrade and rollback

Before every upgrade:

1. Read the release notes and migration notes.
1. Take and verify a database backup.
1. Record the current application image or Git commit.
1. Schedule a maintenance window and ensure a recovery owner is available.
1. Apply the new version and monitor startup and health.

For the Compose reference deployment:

```bash
docker compose build --pull api
docker compose up -d --force-recreate api
docker compose logs --tail=200 api
curl --fail http://127.0.0.1:8080/actuator/health
```

Flyway applies forward migrations during application startup. Do not assume migrations can be reversed automatically. If an upgrade fails after a schema change, follow the release-specific recovery instructions; restoring the matching pre-upgrade database backup may be required.

Use `docker compose down` to stop the stack while preserving the database volume. **Do not use `docker compose down -v` as a routine upgrade or rollback command**; it deletes the local database volume.

## 7. Credential and agent incident response

### Suspected administrator-key exposure

1. Restrict access to the console and administrative API.
1. Generate a new high-entropy administrator key in the deployment's secret manager.
1. Update the deployment secret and restart the API.
1. Disconnect existing console sessions and verify that the old key is rejected.
1. Review administrative audit events and preserve relevant evidence.

### Suspected agent-key compromise

1. Use the administrative API to suspend or revoke the affected agent.
1. Replace its granted capability set with an empty list where appropriate.
1. Review its security events, alerts, and audit history.
1. Create a new agent identity with a newly generated key; do not reuse the compromised private key.
1. Document the incident and assess whether data or downstream systems were affected.

A revoked identity is not reactivated. A new identity and key are required.

### Suspected data exposure

Contain the affected system, preserve logs and backups, identify the data categories and people potentially affected, and follow the organization's incident-response and privacy-notification procedures. The deploying organization remains responsible for assessing GDPR notification duties and applicable deadlines with its privacy/legal specialists.

## 8. Data retention and privacy operations

The default retention values are documented in the configuration table and privacy baseline. The cleanup job removes expired alerts before their source events so evidence references do not outlive event retention.

Before changing retention values, document the purpose, legal basis where applicable, operational impact, and backup implications. Backups and exported logs require their own retention and deletion controls.

Do not place prompts, model outputs, personal data, customer records, secrets, or confidential business content in agent display names, operator references, resource references, or security-event metadata.

## 9. Known v0.1 limitations

- The Python SDK gateway is a cooperative wrapper, not a network proxy or sandbox. An agent can bypass it if direct tool access remains available.
- The platform sees only events and tool/API paths instrumented by the deployment; it cannot monitor traffic that bypasses those integrations.
- Detection rules provide explainable signals, not proof of malicious intent or guaranteed attack detection.
- The preview does not autonomously block arbitrary production traffic.
- Registration and proof of key possession do not certify an operator's legal identity or an agent's safety.
- The project does not certify GDPR compliance.

Use network-level enforcement, organizational IAM, endpoint protection, secure development, monitoring, and human incident response as complementary controls.
