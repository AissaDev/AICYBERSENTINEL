# End-to-end demo agent

This example registers one local demo identity, verifies its Ed25519 proof of possession, grants the minimum event-submission capability, and sends a synthetic high-severity security signal.

It does not execute an exploit, send a prompt, or inspect customer data.

## Prerequisites

1. Start the backend and PostgreSQL with the instructions in [backend/README.md](../../../backend/README.md).
2. Install the SDK from this directory:

       python -m pip install ..

3. Set the administrator key in your environment. Do not put it in source control.

       export AICYSENTINEL_ADMIN_API_KEY="your-local-admin-key"
       # PowerShell: $env:AICYSENTINEL_ADMIN_API_KEY="your-local-admin-key"

4. Run the example:

       python demo_agent.py

On Windows PowerShell, use `$env:AICYSENTINEL_ADMIN_API_KEY="your-local-admin-key"` and then `python .\examples\demo_agent.py` from the `sdk/python` directory.

The script prompts for a passphrase and stores an encrypted Ed25519 private key plus the demo agent ID in the local `.local-demo/` directory. For non-interactive CI only, `AICYSENTINEL_DEMO_PASSPHRASE` can supply the passphrase. That directory is excluded from Git. The admin key is read from the environment and is never written to the state directory.

## What to expect

- The first run registers and verifies a demo agent.
- The script explicitly grants only `submit:security-events` and `tools:demo:read`.
- It submits a synthetic `PROMPT_INJECTION_DETECTED` event with a harmless resource reference.
- The script executes a harmless local read callable through `AgentGateway`, then proves an ungranted write callable is not invoked. The server records the denial as `TOOL_ACCESS_DENIED`.
- The AgentShield console should show the agent and the resulting rule-based alerts.

Later runs reuse the same local identity and submit another synthetic signal. The alert cooldown may suppress duplicate alerts for the same rule for five minutes.

## Reset the demo

Stop using the demo identity and, if desired, suspend or revoke it through the protected admin API. Then remove the local `.local-demo/` directory to delete the encrypted private key and local ID. Removing local files does not delete the server-side registry record.
