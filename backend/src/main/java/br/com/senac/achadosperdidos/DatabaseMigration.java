
package br.com.senac.achadosperdidos;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseMigration implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        addColumnIfNotExists("items", "type");
        addColumnIfNotExists("items", "color");

        addColumnIfNotExists("lost_items", "type");
        addColumnIfNotExists("lost_items", "color");
    }

    private void addColumnIfNotExists(String table, String column) {
        var columns = jdbcTemplate.queryForList(
        "PRAGMA table_info(" + table + ")"
        );

        boolean exists = columns.stream()
            .anyMatch(c -> column.equals(c.get("name")));

        if (!exists) {
            jdbcTemplate.execute(
                "ALTER TABLE " + table + " ADD COLUMN " + column + " TEXT"
            );
        }
    }
}
