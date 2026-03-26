# Test Templates — Controller (@WebMvcTest)

Use for: `@RestController` classes. Tests the HTTP layer in isolation — Spring MVC wiring,
request mapping, serialization, validation, and HTTP status codes.
The service layer is always mocked.

## Key rules
- Use `@WebMvcTest([ControllerClass].class)` — loads only the web slice, not the full context
- Inject `MockMvc` via `@Autowired`
- Mock the service with `@MockBean` (not `@Mock`) so Spring injects it into the controller
- Assert HTTP status, response body, and headers — not internal state
- Use `andExpect(jsonPath(...))` for JSON field assertions

## Imports

```java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
```

## Template

```java
package com.example;

@WebMvcTest([ControllerClass].class)
@DisplayName("[ControllerClass] tests")
class [ControllerClass]Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private [ServiceClass] service;  // one @MockBean per service dependency

    @Nested
    @DisplayName("POST /api/[resource]")
    class Create {

        @Test
        @DisplayName("should return 201 and created resource when request is valid")
        void shouldReturn201_whenRequestIsValid() throws Exception {
            // Given
            var request = new [RequestDto]("field-value");
            var created = new [Domain](1L, "field-value");
            when(service.create(any())).thenReturn(created);

            // When & Then
            mockMvc.perform(post("/api/[resource]")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.fieldName").value("field-value"));
        }

        @Test
        @DisplayName("should return 400 when request body is invalid")
        void shouldReturn400_whenRequestIsInvalid() throws Exception {
            mockMvc.perform(post("/api/[resource]")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}"))
                .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/[resource]/{id}")
    class GetById {

        @Test
        @DisplayName("should return 200 and resource when found")
        void shouldReturn200_whenFound() throws Exception {
            var domain = new [Domain](1L, "field-value");
            when(service.findById(1L)).thenReturn(domain);

            mockMvc.perform(get("/api/[resource]/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
        }

        @Test
        @DisplayName("should return 404 when not found")
        void shouldReturn404_whenNotFound() throws Exception {
            when(service.findById(anyLong()))
                .thenThrow(new [NotFoundException]("not found"));

            mockMvc.perform(get("/api/[resource]/99"))
                .andExpect(status().isNotFound());
        }
    }
}
```

## Note on @ControllerAdvice
`@ControllerAdvice` / `@ExceptionHandler` classes are excluded from the unit TDD cycle.
`@WebMvcTest` loads them automatically when they are in the same package — the 404/400
status assertions above implicitly validate the handler behaviour.
No separate `GlobalExceptionHandlerTest` is needed.
