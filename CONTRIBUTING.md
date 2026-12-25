# Contributing

Thank you for considering a contribution. AICyberSentinel is in an early design phase; thoughtful questions and rigorous reviews are especially valuable.

## Ways to contribute

- Review the threat model and identify missing attacker capabilities or assumptions.
- Improve identity, registration, authorization, and revocation proposals.
- Review privacy, data minimization, and operational resilience decisions.
- Propose interoperable protocols and existing standards worth reusing.
- Add tests, prototypes, documentation, and integrations as interfaces mature.

## Before opening a pull request

1. Search existing issues and pull requests.
2. For significant architectural changes, open an issue or propose an ADR first.
3. Keep changes focused and explain the problem being solved.
4. Add tests for executable behavior and update documentation for interface changes.
5. Never include secrets, live credentials, personal data, customer data, or sensitive production logs.

## Pull request checklist

- [ ] Clear purpose and scope.
- [ ] Security and privacy implications described.
- [ ] Compatibility and migration implications considered.
- [ ] Documentation and tests updated where appropriate.
- [ ] No secrets or sensitive data included.
- [ ] Licensing and provenance of new material are clear.

Avoid inventing cryptographic primitives. Prefer reviewed, widely deployed standards and libraries. Security-sensitive implementations require focused review and tests.

By intentionally submitting a contribution, you agree that it is licensed under the license applicable to the destination material: Apache-2.0 for code and CC-BY-4.0 for normative specifications/documentation, unless a different license is explicitly agreed in writing. You confirm that you have the right to submit it.
