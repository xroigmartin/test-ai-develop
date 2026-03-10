package xroigmartin.test_ia_develop.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class TodoIdTest {

    @Test
    void should_create_todo_id_with_valid_value() {
        var id = TodoId.of("abc-123");

        assertThat(id.value()).isEqualTo("abc-123");
    }

    @Test
    void should_create_new_random_id() {
        var id = TodoId.newId();

        assertThat(id.value()).isNotBlank();
    }

    @Test
    void should_throw_when_value_is_null() {
        assertThatThrownBy(() -> TodoId.of(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_throw_when_value_is_blank() {
        assertThatThrownBy(() -> TodoId.of(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void should_be_equal_when_same_value() {
        var id1 = TodoId.of("same-id");
        var id2 = TodoId.of("same-id");

        assertThat(id1).isEqualTo(id2);
    }

    @Test
    void should_not_be_equal_when_different_value() {
        var id1 = TodoId.of("id-1");
        var id2 = TodoId.of("id-2");

        assertThat(id1).isNotEqualTo(id2);
    }

    @Test
    void should_generate_unique_ids() {
        var id1 = TodoId.newId();
        var id2 = TodoId.newId();

        assertThat(id1).isNotEqualTo(id2);
    }
}
