package xroigmartin.test_ia_develop.domain.model;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.exception.InvalidTodoTitleException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TodoTitleTest {

    @Test
    void should_create_valid_title() {
        var title = new TodoTitle("Aprender hexagonal");
        assertThat(title.value()).isEqualTo("Aprender hexagonal");
    }

    @Test
    void should_throw_when_title_is_blank() {
        assertThatThrownBy(() -> new TodoTitle(""))
                .isInstanceOf(InvalidTodoTitleException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void should_throw_when_title_is_null() {
        assertThatThrownBy(() -> new TodoTitle(null))
                .isInstanceOf(InvalidTodoTitleException.class);
    }

    @Test
    void should_throw_when_title_exceeds_100_characters() {
        var longTitle = "a".repeat(101);
        assertThatThrownBy(() -> new TodoTitle(longTitle))
                .isInstanceOf(InvalidTodoTitleException.class)
                .hasMessageContaining("100");
    }

    @Test
    void should_accept_title_with_exactly_100_characters() {
        var maxTitle = "a".repeat(100);
        var title = new TodoTitle(maxTitle);
        assertThat(title.value()).hasSize(100);
    }
}
