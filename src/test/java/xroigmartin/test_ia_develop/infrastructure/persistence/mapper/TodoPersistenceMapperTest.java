package xroigmartin.test_ia_develop.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TodoPersistenceMapperTest {

    private final TodoPersistenceMapper mapper = new TodoPersistenceMapper();

    @Test
    void shouldMapJpaEntityToDomain() {
        TodoJpaEntity entity = new TodoJpaEntity();
        entity.setId(1L);
        entity.setTitle("Comprar leche");
        entity.setDescription("Sin lactosa");
        entity.setCompleted(false);
        LocalDateTime now = LocalDateTime.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        Todo domain = mapper.toDomain(entity);

        assertThat(domain.getId().value()).isEqualTo(1L);
        assertThat(domain.getTitle()).isEqualTo("Comprar leche");
        assertThat(domain.getDescription()).isEqualTo("Sin lactosa");
        assertThat(domain.isCompleted()).isFalse();
        assertThat(domain.getCreatedAt()).isEqualTo(now);
        assertThat(domain.getUpdatedAt()).isEqualTo(now);
    }
}
