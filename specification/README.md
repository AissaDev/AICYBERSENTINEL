# Specifications

This directory contains draft normative specifications and protocol proposals.

## Status vocabulary

- **Draft:** under active discussion; breaking changes expected.
- **Proposed:** sufficiently structured for review; not yet adopted.
- **Accepted:** adopted for this project version after documented review.
- **Deprecated:** retained for reference but superseded.
- **Withdrawn:** no longer maintained.

These labels describe project decisions only. They do not imply recognition by an external standards body.

## Writing requirements

Each specification should include status, version, authorship/maintainer, scope, terminology, normative language, security and privacy considerations, error handling, compatibility rules, examples, conformance tests, open questions, and references to existing standards.

Use MUST, MUST NOT, SHOULD, SHOULD NOT, and MAY only with explicit normative intent and a clear definition of how requirements are evaluated.

## Draft workstreams

- `identity/` — logical agent and deployment identity.
- `registration/` — enrollment, ownership proof, lifecycle, status.
- `trust/` — trust anchors, delegation, verification, revocation.
- `protocol/` — wire formats, discovery, interoperability.

Do not introduce custom cryptographic algorithms. Prefer established, reviewed standards and libraries.
