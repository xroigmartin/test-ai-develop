package xroigmartin.test_ia_develop.infrastructure.web.dto;

import java.time.Instant;

public record TodoResponse(
        String id,
        String title,
        String description,
        boolean completed,
        Instant createdAt,
        Instant updatedAt
) {
}
