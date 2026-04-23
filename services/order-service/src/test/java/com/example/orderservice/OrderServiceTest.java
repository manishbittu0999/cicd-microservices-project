package com.example.orderservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private WebClient.Builder webClientBuilder;

    @InjectMocks
    private OrderService orderService;

    private Order testOrder;

    @BeforeEach
    void setUp() {
        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setUserId(1L);
        testOrder.setProductId(1L);
        testOrder.setQuantity(2);
        testOrder.setTotalPrice(new BigDecimal("1999.98"));
        testOrder.setStatus(Order.OrderStatus.PENDING);
        testOrder.setShippingAddress("123 Main St, Pune");
    }

    @Test
    void testGetAllOrders() {
        when(orderRepository.findAll()).thenReturn(Arrays.asList(testOrder));
        List<Order> orders = orderService.getAllOrders();
        assertEquals(1, orders.size());
    }

    @Test
    void testGetOrderById() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        Order order = orderService.getOrderById(1L);
        assertNotNull(order);
        assertEquals(Order.OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void testUpdateOrderStatus() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any())).thenReturn(testOrder);
        Order updated = orderService.updateOrderStatus(1L, Order.OrderStatus.CONFIRMED);
        verify(orderRepository).save(any());
    }

    @Test
    void testDeleteOrder_pending() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        doNothing().when(orderRepository).delete(testOrder);
        orderService.deleteOrder(1L);
        verify(orderRepository).delete(testOrder);
    }

    @Test
    void testDeleteOrder_nonPending() {
        testOrder.setStatus(Order.OrderStatus.SHIPPED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        assertThrows(RuntimeException.class, () -> orderService.deleteOrder(1L));
    }
}
