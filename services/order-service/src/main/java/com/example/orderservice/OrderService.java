package com.example.orderservice;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final WebClient.Builder webClientBuilder;

    @Value("${product.service.url:http://product-service:8082}")
    private String productServiceUrl;

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }

    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public Order createOrder(Order order) {
        // Fetch product price from product-service
        try {
            Map productData = webClientBuilder.build()
                    .get()
                    .uri(productServiceUrl + "/api/products/" + order.getProductId())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (productData != null && productData.containsKey("price")) {
                BigDecimal price = new BigDecimal(productData.get("price").toString());
                order.setTotalPrice(price.multiply(BigDecimal.valueOf(order.getQuantity())));
            }
        } catch (Exception e) {
            // Fallback: set a placeholder total price if product-service unavailable
            order.setTotalPrice(BigDecimal.ZERO);
        }

        order.setStatus(Order.OrderStatus.PENDING);
        return orderRepository.save(order);
    }

    public Order updateOrderStatus(Long id, Order.OrderStatus status) {
        Order order = getOrderById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }

    public Order updateOrder(Long id, Order orderDetails) {
        Order order = getOrderById(id);
        order.setQuantity(orderDetails.getQuantity());
        order.setShippingAddress(orderDetails.getShippingAddress());
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new RuntimeException("Only PENDING orders can be deleted");
        }
        orderRepository.delete(order);
    }
}
