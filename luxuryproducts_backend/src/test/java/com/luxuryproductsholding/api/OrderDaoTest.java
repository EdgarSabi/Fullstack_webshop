package com.luxuryproductsholding.api;

import com.luxuryproductsholding.api.dao.*;
import com.luxuryproductsholding.api.dto.OrderDTO;
import com.luxuryproductsholding.api.dto.OrderItemDTO;
import com.luxuryproductsholding.api.models.*;
import com.luxuryproductsholding.api.services.GiftcardService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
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

    @Mock
    private GiftcardService giftcardService;

    @Mock
    private UsedGiftcardRepository usedGiftcardRepository;

    @InjectMocks
    private OrderDAO orderDao;

    private CustomUser mockUser;
    private Product mockProduct;

    private Product mockGiftcardProduct;
    private Giftcard mockGiftcard;

    @BeforeEach
    void setUp() {
        mockUser = new CustomUser();
        mockUser.setUserId(1L);

        mockProduct = new Product();
        mockProduct.setName("Test Product");
        mockProduct.setPrice(123.45);

        mockGiftcardProduct = new Product();
        mockGiftcardProduct.setProductId(2L);
        mockGiftcardProduct.setName("Gift Card");
        mockGiftcardProduct.setPrice(50.0);
        mockGiftcardProduct.setGiftcard(true);

        mockGiftcard = new Giftcard();
        mockGiftcard.setCode("TESTGC123");
        mockGiftcard.setOriginalAmount(50.0);
        mockGiftcard.setCurrentBalance(50.0);
        mockGiftcard.setActive(true);
        mockGiftcard.setOwner(mockUser);
        mockGiftcard.setProduct(mockGiftcardProduct);
    }

    @Test
    void testCreateOrder_Success() {
        // Arrange
        OrderItemDTO item = new OrderItemDTO(2, 246.90, 100L, 3L, 0L);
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
        OrderItemDTO item = new OrderItemDTO(1, 100.0, 999L, 3L, 0L);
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

    @Test
    void testCreateOrder_WithGiftcardProduct() {
        // Arrange
        OrderItemDTO item = new OrderItemDTO(2, 100.0, 2L, 1L, 0L);
        OrderDTO orderDTO = new OrderDTO(100.0, "2025-05-24", "PENDING", 1L, List.of(item));

        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(productRepository.findById(2L)).thenReturn(Optional.of(mockGiftcardProduct));

        Order mockOrder = new Order(100.0, "2025-05-24", "PENDING", mockUser);
        when(orderRepository.save(any(Order.class))).thenReturn(mockOrder);

        OrderItem savedOrderItem = new OrderItem();
        savedOrderItem.setOrderItemId(1L);
        savedOrderItem.setProduct(mockGiftcardProduct);
        savedOrderItem.setQuantity(2);
        savedOrderItem.setSubtotal(100.0);
        savedOrderItem.setOrder(mockOrder);
        when(orderItemRepository.save(any(OrderItem.class))).thenReturn(savedOrderItem);

        when(giftcardService.createGiftcard(eq(2L), eq(1L), eq(50.0), any(OrderItem.class)))
            .thenReturn(mockGiftcard);

        // Act
        Order result = orderDao.creatOrder(orderDTO);

        // Assert
        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());

        // Verify that orderItemRepository.save was called twice:
        // 1. First to save the initial order item
        // 2. Second to save the order item with giftcards (our fix)
        verify(orderItemRepository, times(2)).save(any(OrderItem.class));

        // Verify that giftcardService.createGiftcard was called for each quantity
        verify(giftcardService, times(2)).createGiftcard(eq(2L), eq(1L), eq(50.0), any(OrderItem.class));
    }
}
