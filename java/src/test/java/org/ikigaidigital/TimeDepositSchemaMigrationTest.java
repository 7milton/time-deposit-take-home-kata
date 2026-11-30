package org.ikigaidigital;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class TimeDepositSchemaMigrationTest {
    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Test
    void upgradesPopulatedV1ToTheAssignmentSchema() {
        var dataSource = new DriverManagerDataSource(postgres.getJdbcUrl(), postgres.getUsername(),
            postgres.getPassword());
        Flyway.configure().dataSource(dataSource).target("1").load().migrate();
        var jdbc = new JdbcTemplate(dataSource);
        int depositId = jdbc.queryForObject("""
            INSERT INTO time_deposits (plan_type, days, balance) VALUES ('student', 90, 1000.01) RETURNING id
            """, Integer.class);
        int withdrawalId = jdbc.queryForObject("""
            INSERT INTO withdrawals (time_deposit_id, amount, date) VALUES (?, 12.49, DATE '2026-02-01') RETURNING id
            """, Integer.class, depositId);

        Flyway.configure().dataSource(dataSource).load().migrate();

        assertThat(jdbc.queryForObject("""
            SELECT count(*) FROM timeDeposits d JOIN withdrawals w ON w.timeDepositId = d.id
            WHERE d.id = ? AND w.id = ? AND d.planType = 'student' AND d.days = 90 AND d.balance = 1000.01
              AND w.amount = 12.49 AND w.date = DATE '2026-02-01'
            """, Integer.class, depositId, withdrawalId)).isEqualTo(1);
    }
}
