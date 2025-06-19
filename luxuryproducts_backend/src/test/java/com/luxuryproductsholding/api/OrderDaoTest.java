package com.luxuryproductsholding.api;

import com.luxuryproductsholding.api.dao.*;
import com.luxuryproductsholding.api.dto.OrderDTO;
import com.luxuryproductsholding.api.dto.OrderItemDTO;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.models.Order;
import com.luxuryproductsholding.api.models.OrderItem;
import com.luxuryproductsholding.api.models.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderDaoTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @InjectMocks
    private OrderDAO orderDao;

    private CustomUser mockUser;
    private Product mockProduct;

    @BeforeEach
    void setUp() {
        mockUser = new CustomUser();
        mockUser.setUserId(1L);

        mockProduct = new Product();
        mockProduct.setName("Test Product");
        mockProduct.setPrice(123.45);
    }

    @Test
    void testCreateOrder_Success() {
        // Arrange
        OrderItemDTO item = new OrderItemDTO(2, 246.90, 100L, 0L);
        OrderDTO orderDTO = new OrderDTO(246.90, "2025-05-24", "PENDING", 1L, List.of(item));

        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(productRepository.findById(100L)).thenReturn(Optional.of(mockProduct));

        Order mockOrder = new Order(246.90, "2025-05-24", "PENDING", mockUser);
        when(orderRepository.save(any(Order.class))).thenReturn(mockOrder);

        // Act
        Order result = orderDao.creatOrder(orderDTO);

        // Assert
        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        verify(orderRepository).save(any(Order.class));
        verify(orderItemRepository).save(any(OrderItem.class));
    }

    @Test
    void testCreateOrder_UserNotFound() {
        // Arrange
        OrderDTO orderDTO = new OrderDTO(200.0, "2025-05-24", "PENDING", 999L, List.of());

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderDao.creatOrder(orderDTO)
        );
        assertTrue(exception.getReason().contains("User not found"));
    }

    @Test
    void testCreateOrder_ProductNotFound() {
        // Arrange
        OrderItemDTO item = new OrderItemDTO(1, 100.0, 999L, 0L);
        OrderDTO orderDTO = new OrderDTO(100.0, "2025-05-24", "PENDING", 1L, List.of(item));

        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderDao.creatOrder(orderDTO)
        );
        assertTrue(exception.getReason().contains("Product not found"));
    }
}
