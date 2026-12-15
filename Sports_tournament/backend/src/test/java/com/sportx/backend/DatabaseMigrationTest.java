package com.sportx.backend;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatabaseMigrationTest {

    @Test
    void migrationsPreserveTheRecentStandingsForm() throws Exception {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:migration_test;MODE=MySQL;DB_CLOSE_DELAY=-1");
        dataSource.setUser("sa");

        Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .target(MigrationVersion.fromVersion("1"))
                .load()
                .migrate();

        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("INSERT INTO roles (id, name) VALUES (1, 'ROLE_ADMIN')");
            statement.executeUpdate("INSERT INTO users (id, username, email, password_hash, full_name, role_id) "
                    + "VALUES (1, 'admin', 'admin@sportx.test', 'test-hash', 'Admin', 1)");
            statement.executeUpdate("INSERT INTO sports (id, name, category, min_squad_size, max_squad_size) "
                    + "VALUES (1, 'Football', 'TEAM', 7, 11)");
            statement.executeUpdate("INSERT INTO tournaments (id, name, sport_id, organizer_id, start_date, end_date) "
                    + "VALUES (1, 'Test Cup', 1, 1, '2027-01-01', '2027-01-02')");
            statement.executeUpdate("INSERT INTO teams (id, name, college_name, tournament_id) "
                    + "VALUES (1, 'Test Team', 'Test College', 1)");
            statement.executeUpdate("INSERT INTO standings (id, tournament_id, team_id, form_guide) "
                    + "VALUES (1, 1, 1, 'WDLWLD')");

            statement.executeUpdate("CREATE TABLE standing_form_results ("
                    + "id BIGINT AUTO_INCREMENT PRIMARY KEY, standing_id BIGINT NOT NULL, "
                    + "sequence_no INT NOT NULL, result_code CHAR(1) NOT NULL)");
            String migrationSql;
            try (var input = getClass().getResourceAsStream("/db/migration/V2__normalize_standings_and_query_indexes.sql")) {
                migrationSql = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            }
            Matcher migrationInsert = Pattern.compile("INSERT INTO standing_form_results.*?;", Pattern.DOTALL)
                    .matcher(migrationSql);
            if (!migrationInsert.find()) {
                throw new IllegalStateException("V2 form-result data migration was not found");
            }
            statement.execute(migrationInsert.group());

            List<String> outcomes = new ArrayList<>();
            try (ResultSet results = statement.executeQuery("SELECT result_code FROM standing_form_results "
                    + "WHERE standing_id = 1 ORDER BY sequence_no")) {
                while (results.next()) {
                    outcomes.add(results.getString(1));
                }
            }
            assertEquals(List.of("D", "L", "W", "L", "D"), outcomes);
        }
    }
}
