# DataChannel Test Automation

Independent Maven project for testing the DataChannel application.

## Scope

- JUnit 5 and Mockito for automated tests.
- Selenium WebDriver for browser/UI tests.
- REST Assured for API tests.
- JDBC for database verification where appropriate.
- Test data, configuration, logging and reporting.

## Responsibilities

Backend unit tests belong in `datachannel/backend/src/test`. This project focuses on API, UI, integration and end-to-end tests against a running DataChannel environment.

## Run

After creating the Maven `pom.xml` and configuring the test environment:

```bash
mvn clean test
```

Never commit real credentials or production data.
