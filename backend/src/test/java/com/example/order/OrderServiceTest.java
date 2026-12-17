package com.example.order;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.AdditionalMatchers.eq;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    PaymentGateway gateway;

    @InjectMocks
    OrderService service;

    @Test
    void successfulPaymentGivesPaidOrder() {
        when(gateway.charge("C-1", 60.0)).thenReturn(true);
        Order order = service.checkout("C-1", 2, 30);
        assertEquals("PAID", order.getStatus());
        assertEquals(60.0, order.getTotal(), 0.001);
        verify(gateway).charge("C-1", 60.0);
    }

    @Test
    void declinedPaymentGivesFailedOrder() {
        when(gateway.charge("C-1", 60.0)).thenReturn(false);
        Order order = service.checkout("C-1", 2, 30);
        assertEquals("FAILED", order.getStatus());
    }

    @Test
    void missingCustomerIdIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(null, 1, 10));
        assertThrows(IllegalArgumentException.class, () -> service.checkout("  ", 1, 10));
        verifyNoInteractions(gateway);
    }

    @Test
    void zeroQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("C-1", 0, 10));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("C-1", -1, 10));
        verifyNoInteractions(gateway);
    }

    @Test
    void zeroOrNegativePriceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("C-1", 1, 0));
        assertThrows(IllegalArgumentException.class, () -> service.checkout("C-1", 1, -5));
        verifyNoInteractions(gateway);
    }

    @Test
    void subtotalOfExactly100HasNoDiscount() {
        when(gateway.charge(eq("C-1"), anyDouble())).thenReturn(true);
        Order order = service.checkout("C-1", 2, 50);
        assertEquals(100.0, order.getTotal(), 0.001);
        verify(gateway).charge("C-1", 100.0);
    }

    @Test
    void subtotalJustAbove100GetsDiscount() {
        when(gateway.charge(eq("C-1"), anyDouble())).thenReturn(true);
        Order order = service.checkout("C-1", 1, 101);
        assertEquals(90.9, order.getTotal(), 0.001);
        verify(gateway).charge(eq("C-1"), eq(90.9, 0.001));
    }
}