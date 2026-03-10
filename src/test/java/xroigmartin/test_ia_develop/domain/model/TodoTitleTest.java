package xroigmartin.test_ia_develop.domain.model;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.exception.InvalidTodoTitleException;

import static org.assertj.core.api.Assertions.*;

class TodoTitleTest {

    @Test
    void should_create_title_with_valid_value() {
        var title = TodoTitle.of("My Todo Task");

        assertThat(title.value()).isEqualTo("My Todo Task");
    }

    @Test
    void should_throw_when_title_is_blank() {
        assertThatThrownBy(() -> TodoTitle.of(""))
                .isInstanceOf(InvalidTodoTitleException.class);
    }

    @Test
    void should_throw_when_title_is_null() {
        assertThatThrownBy(() -> TodoTitle.of(null))
                .isInstanceOf(InvalidTodoTitleException.class);
    }

    @Test
    void should_throw_when_title_exceeds_100_characters() {
        var longTitle = "a".repeat(101);

        assertThatThrownBy(() -> TodoTitle.of(longTitle))
                .isInstanceOf(InvalidTodoTitleException.class);
    }

    @Test
    void should_accept_title_of_exactly_100_characters() {
        var title = TodoTitle.of("a".repeat(100));

        assertThat(title.value()).hasSize(100);
    }

    @Test
    void should_be_equal_when_same_value() {
        var title1 = TodoTitle.of("Same Title");
        var title2 = TodoTitle.of("Same Title");

        assertThat(title1).isEqualTo(title2);
    }
}
