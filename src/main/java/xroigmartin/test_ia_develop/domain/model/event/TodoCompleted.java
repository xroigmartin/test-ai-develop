package xroigmartin.test_ia_develop.domain.model.event;

import java.time.LocalDateTime;

public record TodoCompleted(Long todoId, LocalDateTime occurredAt) {}
