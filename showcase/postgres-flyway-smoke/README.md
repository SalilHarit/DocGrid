# PostgreSQL and Flyway smoke test

This standalone DocGrid example runs the foundation migration against a fresh PostgreSQL container. It demonstrates the reproducible-migration check in [requirement NFR-05](../requirements.md) and the database portion of verification case T14. See [the review write-up](../local-verification.md) for how the full backend build uses the same check.

## Run locally

Use JDK 21, [Gradle 9.9.3](https://gradle.org/releases/), and a running Docker engine configured for Linux containers. The first run may download build dependencies and the pinned PostgreSQL image.

From the public repository root, run:

```sh
cd showcase/postgres-flyway-smoke
gradle --no-daemon clean test
```

The test starts a disposable database with a generated password and a dynamic port. It checks that Flyway applied V1 once, that the schema has the expected comment, and that a second migration run applies zero changes. The test closes the container when it finishes. Gradle writes its report to `build/reports/tests/test/index.html`.

## Verification result

On 3 December 2026, `gradle --no-daemon clean test` passed on Windows with JDK 21, Gradle 9.9.3, and PostgreSQL 17.12 in Docker. Gradle recorded one test, zero failures, and zero skips. The test JVM uses UTC so JDBC connections are independent of the host time zone.
