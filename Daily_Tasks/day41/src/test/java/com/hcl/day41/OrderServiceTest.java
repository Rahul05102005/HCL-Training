package com.hcl.day41;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Mockito unit tests")
class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private NotificationSender notificationSender;
    @InjectMocks
    private OrderService orderService;
    @Captor
    private ArgumentCaptor<Order> orderCaptor;

    @Test
    @DisplayName("saves, notifies and returns the saved order")
    void placesOrderSuccessfully() {
        Order request = new Order("ORD-1", "buyer@example.com", 2_500);
        Order saved = new Order("ORD-1", "buyer@example.com", 2_500);
        when(orderRepository.save(request)).thenReturn(saved);

        Order result = orderService.placeOrder(request);

        assertSame(saved, result);
        verify(orderRepository, times(1)).save(orderCaptor.capture());
        assertEquals("ORD-1", orderCaptor.getValue().id());
        assertEquals("buyer@example.com", orderCaptor.getValue().customerEmail());
        assertEquals(2_500, orderCaptor.getValue().totalCents());
        verify(notificationSender).sendOrderConfirmation(saved);
    }

    @Test
    @DisplayName("uses BDDMockito for a successful order")
    void placesOrderWithBddMockito() {
        Order request = new Order("ORD-2", "bdd@example.com", 1_000);
        given(orderRepository.save(request)).willReturn(request);

        Order result = orderService.placeOrder(request);

        assertEquals(request, result);
        then(orderRepository).should().save(request);
        then(notificationSender).should().sendOrderConfirmation(request);
    }

    @Test
    @DisplayName("wraps repository failures and skips notification")
    void handlesRepositoryFailure() {
        Order request = new Order("ORD-3", "failure@example.com", 500);
        when(orderRepository.save(request)).thenThrow(new IllegalStateException("database unavailable"));

        OrderService.OrderProcessingException error = assertThrows(
                OrderService.OrderProcessingException.class,
                () -> orderService.placeOrder(request));

        assertEquals("database unavailable", error.getCause().getMessage());
        verify(orderRepository, times(1)).save(request);
        verify(notificationSender, never()).sendOrderConfirmation(request);
    }

    @Test
    @DisplayName("rejects a null order before calling dependencies")
    void rejectsNullOrder() {
        assertThrows(IllegalArgumentException.class, () -> orderService.placeOrder(null));

        verify(orderRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verify(notificationSender, never()).sendOrderConfirmation(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("validates required order data")
    void validatesOrderData() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order("", "buyer@example.com", 100));
        assertThrows(IllegalArgumentException.class,
                () -> new Order("ORD-4", "buyer@example.com", 0));
    }
}
