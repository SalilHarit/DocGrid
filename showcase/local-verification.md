# How DocGrid checks database migrations locally

DocGrid is a self-hosted PDF processing and search project. Its foundation includes a Spring Boot scaffold and a PostgreSQL migration. PDF upload comes in a later milestone.

The foundation review used a clean checkout with Java 21 and Docker. The verifier checks the pinned Gradle Wrapper and runs the full build. Testcontainers starts a fresh PostgreSQL database, and the Spring Boot integration test verifies that Flyway applied the baseline once and has no remaining migration.

```mermaid
flowchart LR
    PR["Commit under review"] --> Verify["Local verifier"]
    Verify --> Build["Clean Gradle build"]
    Build --> Test["Flyway integration test"]
    Test --> DB["Disposable PostgreSQL"]
    Test --> Evidence["Reviewer records the result"]
```

The foundation check passed five local tests, including the migration test. Each reviewer needs a working Java and Docker setup. The review records the commit and the observed result.

## Run the migration check

The [runnable PostgreSQL and Flyway smoke test](postgres-flyway-smoke/) packages the baseline migration and its assertions in a standalone example.

## Code excerpts

The verifier hashes the checked-in Gradle Wrapper JAR before executing it. If it differs from the pinned checksum, the check stops before starting Gradle.

```powershell
$actualHash = (Get-FileHash -LiteralPath $wrapper -Algorithm SHA256).Hash
if ($actualHash -ne $expectedHash) {
    throw 'Gradle Wrapper JAR checksum does not match the project pin.'
}
```

Spring Boot connects to a fresh PostgreSQL container. The integration test checks the database, the successful V1 migration and the schema comment. A second Flyway run must execute zero migrations.

```java
@Test
void appliesBaselineToFreshPostgresAndLeavesNoPendingMigration() {
    assertThat(jdbc.queryForObject("SELECT current_database()", String.class))
            .isEqualTo("docgrid_test");
    assertThat(jdbc.queryForObject("""
            SELECT count(*) FROM docgrid.flyway_schema_history WHERE version = '1' AND success
            """, Long.class)).isEqualTo(1L);
    assertThat(jdbc.queryForObject("""
            SELECT obj_description('docgrid'::regnamespace, 'pg_namespace')
            """, String.class)).isEqualTo("DocGrid schema managed by Flyway");

    assertThat(flyway.migrate().migrationsExecuted).isZero();
}
```

- What setup detail would you need to reproduce the check on your machine?
- What evidence would make a locally run migration test easier to review?

[Share feedback in DocGrid Issues](https://github.com/SalilHarit/DocGrid/issues)
