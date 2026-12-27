# AgentShield Operator Console

**Status:** Minimal read-only operator interface for the v0.1 preview.

## Open the console

1. Start the local stack using the instructions in [backend/README.md](../../backend/README.md).
2. Open <http://localhost:8080/> in your browser.
3. Enter the administrator API key configured as `AICYSENTINEL_ADMIN_API_KEY`.
4. Select **Connect** to load the latest agent inventory and security alerts.
5. Use **Refresh** to request updated data or **Disconnect** to clear the key from the page's memory.

## Populate a local demo instance

From `sdk/python`, install the SDK and follow the [end-to-end demo instructions](../../sdk/python/examples/README.md). The example creates a verified agent and submits a synthetic signal so the console is not empty. It uses no real attack payload or customer data.

## What it displays

- Up to 100 most recently registered agent identities.
- Agent status, declared capabilities and registration time.
- Up to 100 most recent security alerts across the registry.
- Counts for registered, active and pending agents, plus recent alerts.

The console is intentionally read-only. Lifecycle changes and permission grants remain API operations requiring explicit administrator action; this preview UI does not expose them.

## Security and privacy behavior

- The administrator key is held in a JavaScript variable only. It is not written to localStorage, sessionStorage, cookies or IndexedDB.
- The console uses same-origin API requests and no third-party JavaScript, fonts or analytics.
- The API sends a restrictive Content Security Policy, frame protection, no-referrer policy, content-type protection and no-store cache directive.
- The local Compose stack binds to loopback. For access beyond localhost, use HTTPS and a trusted management network.
- The console displays agent metadata and alert summaries, not prompts or model conversation content.
- The latest-100 limit is a preview constraint, not full pagination or long-term reporting.

## Policy enforcement

The Python SDK can request a signed policy decision before invoking a tool. Denied calls are recorded as `TOOL_ACCESS_DENIED` events and can contribute to repeated-denial detection. The reference wrapper only protects calls routed through it; it cannot observe or block direct tool calls that bypass the wrapper.

## Interpreting alerts

Alerts are produced from agent-reported event metadata and deterministic baseline rules. They are investigative signals, not independent proof that an agent is malicious. An agent can fail to report an event, report misleading data, or operate outside the observed integration boundary.

## Limitations

This console is not a full SOC/SIEM, incident case-management system, multi-tenant enterprise console or compliance dashboard. It does not certify GDPR compliance. The deploying organization remains responsible for access control, lawful basis, notices, retention and operational security.
