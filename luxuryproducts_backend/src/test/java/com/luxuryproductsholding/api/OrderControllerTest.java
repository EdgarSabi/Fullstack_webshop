package com.luxuryproductsholding.api;



import com.luxuryproductsholding.api.controller.OrderController;
import com.luxuryproductsholding.api.dto.OrderDTO;
import com.luxuryproductsholding.api.models.Order;
import com.luxuryproductsholding.api.dao.OrderRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class OrderControllerTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderController orderController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testUpdateOrderWhenOrderExistsShouldUpdateAndReturn200() {
        // Given
        Long orderId = 1L;
        Order existingOrder = new Order();
        existingOrder.setOrderId(orderId);
        existingOrder.setTotalPrice(120.0);
        existingOrder.setDate("2024-01-01");
        existingOrder.setStatus("Pending");
        existingOrder.setRetour(false);

        OrderDTO dto = new OrderDTO();
        dto.totalPrice = 200.0;
        dto.date = "2024-06-01";
        dto.status = "Shipped";
        dto.retour = true;

        Order updatedOrder = new Order();
        updatedOrder.setOrderId(orderId);
        updatedOrder.setTotalPrice(dto.totalPrice);
        updatedOrder.setDate(dto.date);
        updatedOrder.setStatus(dto.status);
        updatedOrder.setRetour(dto.retour);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(existingOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(updatedOrder);

        // When
        ResponseEntity<Order> response = orderController.updateOrder(orderId, dto);

        // Then
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(200.0, response.getBody().getTotalPrice());
        assertEquals("2024-06-01", response.getBody().getDate());
        assertEquals("Shipped", response.getBody().getStatus());
        assertTrue(response.getBody().getRetour());

        verify(orderRepository).save(existingOrder);
    }

    @Test
    void testUpdateOrderWhenOrderNotFoundShouldReturn404() {
        // Given
        Long orderId = 999L;
        OrderDTO dto = new OrderDTO();
        dto.totalPrice = 150.0;
        dto.date = "2024-07-01";
        dto.status = "Cancelled";
        dto.retour = false;

        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        // When
        ResponseEntity<Order> response = orderController.updateOrder(orderId, dto);

        // Then
        assertEquals(404, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(orderRepository, never()).save(any());
    }
}


