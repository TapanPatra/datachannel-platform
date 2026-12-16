# DataChannel Platform – Java Developer & Test Automation Portfolio

A learning and portfolio monorepo containing four complementary tracks:

1. **DataChannel application** – Java/Spring Boot backend, frontend, database and infrastructure.
2. **Automation** – JUnit 5, Mockito, Selenium and REST Assured test automation.
3. **Java mastery** – Core Java, advanced Java, data structures, algorithms and LeetCode.
4. **Learning notes** – structured Markdown study material, examples, exercises and interview preparation.

## Repository map

- `datachannel/` – application source code and deployment infrastructure.
- `automation/` – independent Maven test automation project.
- `java-mastery/` – independent Maven learning and coding project.
- `learning-notes/` – concept notes and study guides.
- `docs/` – project requirements, architecture and API documentation.
- `.github/workflows/` – CI workflows.

## Build strategy

Each Java project has its own `pom.xml`:

- `datachannel/backend/pom.xml`
- `automation/pom.xml`
- `java-mastery/pom.xml`

The frontend has its own `package.json`. The root directory intentionally has no Maven parent POM initially.

## Getting started

1. Read `docs/roadmap/learning-roadmap.md`.
2. Start with `learning-notes/README.md`.
3. Build the DataChannel backend and frontend independently.
4. Add unit tests to the backend.
5. Build UI and API automation in `automation/`.
6. Practise Core Java and DSA in `java-mastery/`.

## Important

Do not commit credentials, access tokens, connection strings, private keys, generated `target/`, test reports, or Terraform state files. Use environment variables and a secret store.
