# Parameterized Tests — JUnit 5

Use when a requirement has multiple input/output combinations that share the same logic.

## @ValueSource — Single parameter, primitive or String

```java
@ParameterizedTest
@ValueSource(strings = {"", " ", "\t", "\n"})
@DisplayName("should reject blank email")
void shouldRejectBlankEmail(String blank) {
    assertThatThrownBy(() -> sut.validate(blank))
        .isInstanceOf(IllegalArgumentException.class);
}
```

## @CsvSource — Multiple parameters inline

```java
@ParameterizedTest(name = "{0} + {1} = {2}")
@CsvSource({
    "1,  2,  3",
    "0,  0,  0",
    "-1, 1,  0",
    "10, 90, 100"
})
void shouldAddCorrectly(int a, int b, int expected) {
    assertThat(sut.add(a, b)).isEqualTo(expected);
}
```

## @MethodSource — Complex objects or many cases

```java
@ParameterizedTest
@MethodSource("invalidOrderProvider")
@DisplayName("should reject invalid orders")
void shouldRejectInvalidOrder(Order order, String expectedMessage) {
    assertThatThrownBy(() -> sut.process(order))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(expectedMessage);
}

static Stream<Arguments> invalidOrderProvider() {
    return Stream.of(
        Arguments.of(orderWithNullId(), "id must not be null"),
        Arguments.of(orderWithNegativeAmount(), "amount must be positive"),
        Arguments.of(orderWithNoItems(), "order must have at least one item")
    );
}
```

## When to use parameterized tests vs separate @Test methods

| Use `@ParameterizedTest` | Use separate `@Test` |
|--------------------------|----------------------|
| Same logic, many inputs  | Different setup or assertions |
| Boundary values (0, -1, MAX) | Different mock behaviour per case |
| Equivalent partitions    | Each case has a distinct business name |
