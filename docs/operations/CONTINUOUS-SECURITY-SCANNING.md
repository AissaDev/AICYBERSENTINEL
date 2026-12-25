# Continuous Security Scanning

The repository uses several complementary checks:

- **CodeQL:** static analysis for Java and Python on pull requests, main-branch updates and a weekly schedule.
- **Dependency review:** pull requests fail when newly introduced dependencies have known high or critical vulnerabilities.
- **Trivy filesystem scan:** reports high and critical vulnerabilities in source dependencies and configuration to GitHub code scanning. Unfixed findings are ignored by default; findings still require review.
- **Trivy container scan:** the backend image build fails on known, fixable critical vulnerabilities.
- **Dependabot:** weekly update proposals for GitHub Actions, Maven, Python packages and the backend base image.

A green pipeline is not a security certification. Review findings, distinguish exploitable from non-exploitable paths, document accepted risk, and keep dependencies current. Never suppress a finding without a written rationale and an owner.
