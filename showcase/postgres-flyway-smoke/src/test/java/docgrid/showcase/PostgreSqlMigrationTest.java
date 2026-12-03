package docgrid.showcase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.DriverManager;
import java.time.Duration;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

class PostgreSqlMigrationTest {
    @Test
    void appliesBaselineOnceOnFreshPostgres() throws Exception {
        var image = DockerImageName.parse(
                "postgres@sha256:97fb53376be3e4fb1a8a61421daa69dcc3bf2fa39bda3259f5245f9a455af1a9");

        try (var postgres = new PostgreSQLContainer(image)
                .withDatabaseName("docgrid_test")
                .withPassword(UUID.randomUUID().toString())
                .withStartupTimeout(Duration.ofSeconds(90))) {
            postgres.start();

            var flyway = Flyway.configure()
                    .dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                    .defaultSchema("docgrid")
                    .load();
            assertEquals(1, flyway.migrate().migrationsExecuted);

            try (var connection = DriverManager.getConnection(
                            postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
                    var statement = connection.createStatement()) {
                statement.setQueryTimeout(5);
                try (var result = statement.executeQuery("""
                        SELECT current_database(),
                               obj_description('docgrid'::regnamespace, 'pg_namespace'),
                               (SELECT count(*) FROM docgrid.flyway_schema_history
                                WHERE version = '1' AND success)
                        """)) {
                    assertTrue(result.next());
                    assertEquals("docgrid_test", result.getString(1));
                    assertEquals("DocGrid schema managed by Flyway", result.getString(2));
                    assertEquals(1L, result.getLong(3));
                }
            }

            assertEquals(0, flyway.migrate().migrationsExecuted);
        }
    }
}
