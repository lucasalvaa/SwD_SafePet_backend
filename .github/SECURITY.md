# Security Policy
> **Disclaimer:** This is a toy web application developed as part of university Software Engineering and Software Dependability courses. It is not intended for production use with real user data, yet it follows industry-standard security practices and CI/CD safeguards.

## Supported Versions
Security updates and patches are applied exclusively to the latest development branch and the current active release:

| Version               | Supported              | Runtime / Framework         |
|:----------------------|:-----------------------|:----------------------------|
| `main` (latest)       | :white_check_mark: Yes | Java 21 / Spring Boot 3.5.x |
| Older tags / branches | :x: No                 | N/A                         |

## Reporting a Vulnerability
Please **do not report security vulnerabilities through public GitHub Issues**.

If you discover a vulnerability, please report it privately using **GitHub Private Vulnerability Reporting** (`Security and Quality` tab > `Advisories` > `Report a vulnerability`) or by contacting the project maintainers directly at `safepet-team@studenti.unisa.it` (please note: this is a fictional email).

Please include:
* A clear description of the vulnerability and its potential impact.
* Steps to reproduce the issue (or a Proof of Concept).
* Affected endpoints, Java classes, or Maven dependencies.

## Vulnerability Prioritization and Remediation
Reported vulnerabilities and automated alerts are triaged based on their **CVSS (Common Vulnerability Scoring System) v3.1** severity score and actual exploitability within the application context:

* **Critical (CVSS 9.0 – 10.0) & High (CVSS 7.0 – 8.9):** Highest priority. Investigated immediately and patched within **24–72 hours** via a dedicated hotfix branch.
* **Medium (CVSS 4.0 – 6.9):** Scheduled for the next sprint or weekly maintenance cycle (typically resolved within **7–14 days**).
* **Low (CVSS 0.1 – 3.9) & Informational:** Reviewed during periodic code cleanup and addressed on a best-effort basis.

## Dependabot and project-specific security measures
This repository uses _Dependabot_ to monitor Maven dependencies (`pom.xml`) and GitHub Actions workflows for known CVEs and version updates.
Every _Dependabot_ PR triggers the CI pipeline, running the full Maven test suite and CodeQL static analysis to ensure no regressions or new security flaws are introduced.
If all CI checks pass and the release notes show no breaking changes, patch and minor security updates are reviewed by a maintainer and merged promptly.
_Dependabot_ is set to ignore major version updates for the `spring-boot-starter-parent`.

In addition to CodeQL's static analysis and _Dependabot_, the application implements the following safeguards:

* **Authentication & Access Control:** Secured via Spring Security using role-based access control and strong password hashing (`BCrypt`).
* **Input Validation & Injection Prevention:** Request payloads are validated using Jakarta Bean Validation (`@Valid`), and database queries rely on Spring Data JPA parameterized queries to prevent SQL Injection.
* **Web Security Headers & CSRF Protection:** Default Spring Security HTTP headers (such as `X-Content-Type-Options`, `X-Frame-Options`, and Content Security Policy) and CSRF tokens are configured to mitigate XSS and Cross-Site Request Forgery attacks.
* **Least Privilege in CI/CD:** GitHub Actions workflows run with minimal `GITHUB_TOKEN` permissions (`contents: read` by default).

## Secrets Management and Rotation
No credentials, API keys, database passwords, or JWT signing secrets are hardcoded or committed to version control.
* **Local Development:** Sensitive values are loaded via environment variables or local `.env` files explicitly excluded via `.gitignore`.
* **CI/CD**: Secrets required by GitHub Actions are stored encrypted in _GitHub Repository Secrets_.
* **Secret Rotation**: Keys and credentials are rotated at the beginning of each major project milestone and whenever team membership changes.
* **Secret Scanning**: GitHub _Secret Scanning_ and _Push Protection_ are enabled to block accidental commits of credentials. If a secret is ever exposed in git history, it is immediately revoked, rotated, and purged from the repository history. 