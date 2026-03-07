package xroigmartin.test_ia_develop.infrastructure.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record TodoResponse(
        UUID id,
        String title,
        String description,
        boolean completed,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
