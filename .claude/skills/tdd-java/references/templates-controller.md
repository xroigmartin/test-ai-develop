# Test Templates — Controller (@WebMvcTest)

Use for: `@RestController` classes. Tests the HTTP layer in isolation — Spring MVC wiring,
request mapping, serialization, validation, and HTTP status codes.
The service layer is always mocked.

## Breaking changes SB3 → SB4 — apply based on detected version

| Element | Spring Boot 3.x | Spring Boot 4.x |
|---|---|---|
| `@WebMvcTest` import | `org.springframework.boot.test.autoconfigure.web.servlet` | `org.springframework.boot.webmvc.test.autoconfigure` |
| `@AutoConfigureMockMvc` import | `org.springframework.boot.test.autoconfigure.web.servlet` | `org.springframework.boot.webmvc.test.autoconfigure` |
| Mock annotation | `@MockBean` — `org.springframework.boot.test.mock.mockito` | `@MockitoBean` — `org.springframework.test.context.bean.override.mockito` |
| `ObjectMapper` | `com.fasterxml.jackson.databind.ObjectMapper` | `tools.jackson.databind.ObjectMapper` |

## Key rules
- Use `@WebMvcTest([ControllerClass].class)` — loads only the web slice, not the full context
- Inject `MockMvc` via `@Autowired`
- Mock the service with `@MockitoBean` (SB4) or `@MockBean` (SB3) — never `@Mock`
- `@ControllerAdvice` is loaded automatically by `@WebMvcTest` — no separate test needed
- Assert HTTP status, response body, and headers — not internal state
- Use `andExpect(jsonPath(...))` for JSON field assertions

## Imports — Spring Boot 3.x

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

## Imports — Spring Boot 4.x

```java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
```

## Template (use `@MockitoBean` for SB4, `@MockBean` for SB3)

```java
package com.example;

@WebMvcTest([ControllerClass].class)
@DisplayName("[ControllerClass] tests")
class [ControllerClass]Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean  // SB3: @MockBean
    private [ServiceClass] service;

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
            // When & Then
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
            // Given
            var domain = new [Domain](1L, "field-value");
            when(service.findById(1L)).thenReturn(domain);

            // When & Then
            mockMvc.perform(get("/api/[resource]/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
        }

        @Test
        @DisplayName("should return 404 when not found")
        void shouldReturn404_whenNotFound() throws Exception {
            // Given
            when(service.findById(anyLong()))
                .thenThrow(new [NotFoundException]("not found"));

            // When & Then
            mockMvc.perform(get("/api/[resource]/99"))
                .andExpect(status().isNotFound());
        }
    }
}
```

## Note on @ControllerAdvice
`@ControllerAdvice` / `@ExceptionHandler` are loaded automatically by `@WebMvcTest`.
The 404/400/409 status assertions above implicitly exercise all exception handlers —
confirmed behaviour: `GlobalExceptionHandler` reaches 100% coverage without a dedicated test.
Never write a separate `GlobalExceptionHandlerTest`.
