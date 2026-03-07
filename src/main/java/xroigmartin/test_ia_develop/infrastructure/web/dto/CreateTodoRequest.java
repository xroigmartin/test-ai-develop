package xroigmartin.test_ia_develop.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTodoRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 100, message = "El título no puede superar los 100 caracteres")
        String title,

        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        String description
) {
}
