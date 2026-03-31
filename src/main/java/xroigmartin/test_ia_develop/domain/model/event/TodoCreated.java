package xroigmartin.test_ia_develop.domain.model.event;

import java.time.LocalDateTime;

public record TodoCreated(Long todoId, String title, LocalDateTime occurredAt) {}
