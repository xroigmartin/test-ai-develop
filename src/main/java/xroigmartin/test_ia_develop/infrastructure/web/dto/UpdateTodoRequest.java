package xroigmartin.test_ia_develop.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTodoRequest(
        @NotBlank @Size(max = 100) String title,
        @Size(max = 500) String description
) {
}
