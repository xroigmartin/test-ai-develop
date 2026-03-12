package xroigmartin.test_ia_develop.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.DatabaseMetaData;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class TodoSchemaMigrationTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void should_create_todos_table() throws Exception {
        try (var conn = dataSource.getConnection()) {
            var tables = conn.getMetaData().getTables(null, null, "TODOS", new String[]{"TABLE"});
            assertThat(tables.next()).isTrue();
        }
    }

    @Test
    void should_have_all_required_columns() throws Exception {
        try (var conn = dataSource.getConnection()) {
            var columns = conn.getMetaData().getColumns(null, null, "TODOS", null);
            var columnNames = new ArrayList<String>();
            while (columns.next()) {
                columnNames.add(columns.getString("COLUMN_NAME").toLowerCase());
            }
            assertThat(columnNames).containsExactlyInAnyOrder(
                    "id", "title", "description", "completed", "created_at", "updated_at"
            );
        }
    }

    @Test
    void should_enforce_title_not_nullable() throws Exception {
        try (var conn = dataSource.getConnection()) {
            var columns = conn.getMetaData().getColumns(null, null, "TODOS", "TITLE");
            assertThat(columns.next()).isTrue();
            assertThat(columns.getInt("NULLABLE")).isEqualTo(DatabaseMetaData.columnNoNulls);
        }
    }

    @Test
    void should_enforce_completed_not_nullable() throws Exception {
        try (var conn = dataSource.getConnection()) {
            var columns = conn.getMetaData().getColumns(null, null, "TODOS", "COMPLETED");
            assertThat(columns.next()).isTrue();
            assertThat(columns.getInt("NULLABLE")).isEqualTo(DatabaseMetaData.columnNoNulls);
        }
    }

    @Test
    void should_have_index_on_completed_column() throws Exception {
        try (var conn = dataSource.getConnection()) {
            var indexes = conn.getMetaData().getIndexInfo(null, null, "TODOS", false, false);
            var indexedColumns = new ArrayList<String>();
            while (indexes.next()) {
                var col = indexes.getString("COLUMN_NAME");
                if (col != null) {
                    indexedColumns.add(col.toLowerCase());
                }
            }
            assertThat(indexedColumns).contains("completed");
        }
    }

    @Test
    void should_have_index_on_created_at_column() throws Exception {
        try (var conn = dataSource.getConnection()) {
            var indexes = conn.getMetaData().getIndexInfo(null, null, "TODOS", false, false);
            var indexedColumns = new ArrayList<String>();
            while (indexes.next()) {
                var col = indexes.getString("COLUMN_NAME");
                if (col != null) {
                    indexedColumns.add(col.toLowerCase());
                }
            }
            assertThat(indexedColumns).contains("created_at");
        }
    }
}
