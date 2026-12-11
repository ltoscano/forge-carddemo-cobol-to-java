# Versions checked on 2026-11-28

Looked up by a subagent of this session (general-purpose, same model) with web search and page fetches on
official sources: Maven Central metadata, the Spring Boot 4.2.0 dependency list (`spring-boot-dependencies-4.2.0.pom`),
the Docker Hub tag API, the Adoptium API, the npm registry, GitHub releases, sources.debian.org. endoflife.date was used
only for support dates. This file reproduces its report; the pages were not reopened by the main session.

| Component | Version | Pinned image tag | Support | Source (date shown) |
| --- | --- | --- | --- | --- |
| Java (Temurin) | 25 LTS, build 25.0.5.1+2 | `eclipse-temurin:25.0.5.1_2-jdk-noble`, `eclipse-temurin:25.0.5.1_2-jre-noble` | Temurin 25 EOL 2033-09-30 | api.adoptium.net/v3/assets/latest/25/hotspot (2026-11-18); Docker Hub (2026-11-20) |
| Spring Boot | 4.2.0 (GA 2026-11-19); Spring Framework 7.1.0; Java 17-27 | n/a | OSS support to 2027-12-31 | docs.spring.io/spring-boot/system-requirements.html; GitHub releases v4.2.0 |
| Spring Batch | 6.1.0 (managed by Boot 4.2.0) | n/a | follows Boot 4.2 | spring-boot-dependencies-4.2.0.pom |
| PostgreSQL | 18.7 (19.0 released 2026-11-19, not chosen) | `postgres:18.7-trixie` | 18 supported to 2030-11-14 | postgresql.org/support/versioning; Docker Hub (2026-11-26) |
| pgjdbc | 42.7.14 managed by Boot; 42.7.15 latest (2026-11-23, security release, 8 CVEs) | n/a | | jdbc.postgresql.org (2026-11-23) |
| Apache Artemis | broker 2.57.0 (2026-09-09); Boot 4.2.0 manages `org.apache.artemis:artemis-bom` 2.57.0 | `apache/artemis:2.57.0` (old repo `apache/activemq-artemis` frozen at 2.44.0) | | artemis.apache.org; Artemis docker and versions docs ("groupId has changed to org.apache.artemis") |
| Flyway | 12.11.0 managed by Boot (13.13.0 upstream); PostgreSQL needs `flyway-database-postgresql`; verified PG versions listed "9.2 and 18" | n/a | | documentation.red-gate.com/fd/postgresql-database-277579325.html |
| Testcontainers | 2.0.5 (managed by Boot); 2.x artifacts renamed `testcontainers-*`; `ArtemisContainer` supports `apache/artemis` | n/a | | GitHub releases; Maven Central |
| Maven | 3.10.2 (3.9.16 previous line; 4.0 not GA, rc-7) | `maven:3.10.2-eclipse-temurin-25-noble` | | maven.apache.org/docs/history.html; Docker Hub (2026-11-23) |
| Angular | 22.3.0 (npm latest 2026-11-18); Node `^22.22.3 || ^24.15.0 || ^26.0.0` | n/a | active to 2027-06, LTS to 2028-06 | angular.dev/reference/releases, /versions; registry.npmjs.org |
| Node.js | 26.13.1 (active LTS, EOL 2029-04-30) | `node:26.13.1-trixie-slim` | | nodejs.org/en/about/previous-releases (2026-11-10); Docker Hub (2026-11-24) |
| nginx (non-root) | unprivileged image newest stable 1.30.6 (upstream stable 1.30.8) | `nginxinc/nginx-unprivileged:1.30.6-alpine` | stable branch | nginx.org; Docker Hub nginxinc/nginx-unprivileged (2026-10-19) |
| GnuCOBOL | 3.2 (2023-07-28); no official image; Debian trixie package `gnucobol3` 3.2-3 (bookworm 3.1.2-5); avoid `gnucobol4` (2020 snapshot) | build from `debian:trixie-slim` + `gnucobol3=3.2-3` (base tag to pin: not looked up) | | gnucobol.sourceforge.io; sources.debian.org |
| Apache PDFBox | 3.0.8 (release date not shown on the page) | n/a | | pdfbox.apache.org/download.html |
| SonarQube Community Build | 26.11.0.134175 | `sonarqube:26.11.0.134175-community` | monthly, no LTS | Docker Hub; GitHub releases (2026-11-04) |

Compatibility notes from the same report:
- Boot 4.2.0 supports Java 17 to 27, so Java 25 is supported.
- Boot 4.2.0 manages Spring Batch 6.1.0 and Framework 7.1.0.
- The Artemis client (managed BOM) and the broker are both 2.57.0. Two names changed: the Maven groupId is now `org.apache.artemis` and the image is now `apache/artemis`.
- pgjdbc vs PostgreSQL 18 is only partly verified: the driver site does not list server versions. Flyway names 18 as verified.
- Angular 22 supports Node 26. Angular 21 does not.
- Docker Engine 29 works with Testcontainers 2.0.5. The known failure applies only to Testcontainers 1.x before 1.21.4 on Engine 29.0 to 29.2.
