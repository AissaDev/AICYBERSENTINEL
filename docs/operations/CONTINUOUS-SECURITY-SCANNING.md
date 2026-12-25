# Continuous Security Scanning

The repository uses several complementary checks:

- **CodeQL:** static analysis for Java and Python on pull requests, main-branch updates and a weekly schedule.
- **Trivy filesystem scan:** reports high and critical vulnerabilities in source dependencies and configuration to GitHub code scanning. Unfixed findings are ignored by default; findings still require review.
- **Trivy container scan:** the backend image build fails on known, fixable critical vulnerabilities.
- **Dependabot:** weekly update proposals for GitHub Actions, Maven, Python packages and the backend base image.

GitHub's Dependency Review action is not currently enabled because the repository's dependency graph setting is disabled. The workflow therefore uses Trivy and Dependabot without claiming that pull-request dependency review is active. The repository owner can enable the dependency graph in GitHub Settings → Security & analysis to add that control later.

A green pipeline is not a security certification. Review findings, distinguish exploitable from non-exploitable paths, document accepted risk, and keep dependencies current. Never suppress a finding without a written rationale and an owner.
