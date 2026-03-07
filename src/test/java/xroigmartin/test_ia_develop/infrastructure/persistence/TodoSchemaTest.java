package xroigmartin.test_ia_develop.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:schematest;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=none",
                "spring.flyway.enabled=true"
        }
)
class TodoSchemaTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void should_have_todos_table_with_all_columns() {
        var columns = jdbcTemplate.queryForList(
                "SELECT LOWER(column_name) FROM information_schema.columns WHERE LOWER(table_name) = 'todos' ORDER BY ordinal_position",
                String.class);

        assertThat(columns).containsExactlyInAnyOrder(
                "id", "title", "description", "completed", "created_at", "updated_at");
    }

    @Test
    void should_have_id_as_primary_key() {
        var pkColumns = jdbcTemplate.queryForList(
                """
                SELECT LOWER(c.column_name)
                FROM information_schema.table_constraints tc
                JOIN information_schema.key_column_usage c
                  ON tc.constraint_name = c.constraint_name
                WHERE tc.constraint_type = 'PRIMARY KEY'
                  AND LOWER(tc.table_name) = 'todos'
                """,
                String.class);

        assertThat(pkColumns).containsExactly("id");
    }

    @Test
    void should_enforce_not_null_on_title() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO todos (id, title, completed, created_at, updated_at) VALUES (?, NULL, FALSE, ?, ?)",
                UUID.randomUUID(), LocalDateTime.now(), LocalDateTime.now()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void should_allow_null_description() {
        jdbcTemplate.update(
                "INSERT INTO todos (id, title, completed, created_at, updated_at) VALUES (?, ?, FALSE, ?, ?)",
                UUID.randomUUID(), "Tarea sin descripción", LocalDateTime.now(), LocalDateTime.now());

        var count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM todos WHERE description IS NULL", Integer.class);
        assertThat(count).isGreaterThanOrEqualTo(1);
    }

    @Test
    void should_enforce_title_max_length() {
        var longTitle = "a".repeat(101);
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO todos (id, title, completed, created_at, updated_at) VALUES (?, ?, FALSE, ?, ?)",
                UUID.randomUUID(), longTitle, LocalDateTime.now(), LocalDateTime.now()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void should_have_index_on_completed_column() {
        var count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.indexes WHERE LOWER(table_name) = 'todos' AND LOWER(index_name) = 'idx_todos_completed'",
                Integer.class);

        assertThat(count).isEqualTo(1);
    }

    @Test
    void should_have_index_on_created_at_column() {
        var count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.indexes WHERE LOWER(table_name) = 'todos' AND LOWER(index_name) = 'idx_todos_created_at'",
                Integer.class);

        assertThat(count).isEqualTo(1);
    }
}
