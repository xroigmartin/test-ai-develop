# Mockito Advanced Patterns

## ArgumentCaptor — Capture values passed to mocks

Use when you need to assert on the exact argument passed to a collaborator.

```java
@Captor
ArgumentCaptor<OrderDto> orderCaptor;

@Test
void shouldSendCorrectOrderToRepository() {
    sut.createOrder(input);

    verify(orderRepository).save(orderCaptor.capture());
    OrderDto captured = orderCaptor.getValue();
    assertThat(captured.getStatus()).isEqualTo(OrderStatus.PENDING);
    assertThat(captured.getAmount()).isEqualByComparingTo(BigDecimal.TEN);
}
```

## Answer — Dynamic return values

Use when the return value depends on the input argument.

```java
when(converter.convert(any(Input.class)))
    .thenAnswer(invocation -> {
        Input arg = invocation.getArgument(0);
        return new Output(arg.getId(), arg.getValue() * 2);
    });
```

## Spy — Partial mocking of real objects

Use only when you must call real methods on part of an object and mock others.
**Prefer full mocks; use Spy only as a last resort.**

```java
@Spy
private EmailFormatter formatter = new EmailFormatter();

// Only stub the one method you want to override
doReturn("mocked-subject").when(formatter).buildSubject(any());
```

## Void methods

```java
// Verify void method was called
doNothing().when(notificationService).send(any());
verify(notificationService).send(argThat(n -> n.getType() == NotificationType.EMAIL));

// Throw from void method
doThrow(new RuntimeException("fail")).when(notificationService).send(any());
```

## Verify interaction counts

```java
verify(service, times(1)).method(any());    // exactly once
verify(service, never()).method(any());      // never called
verify(service, atLeastOnce()).method(any()); // one or more
verify(service, atMost(2)).method(any());    // at most N times
verifyNoInteractions(service);               // zero calls to any method
verifyNoMoreInteractions(service);           // no unexpected calls after verifies
```

## Ordered verification

```java
InOrder inOrder = inOrder(serviceA, serviceB);
inOrder.verify(serviceA).validate(any());
inOrder.verify(serviceB).persist(any());
```
