package com.luxuryproductsholding.api;

import com.luxuryproductsholding.api.dao.OrderDAO;
import com.luxuryproductsholding.api.dao.OrderRepository;
import com.luxuryproductsholding.api.dto.OrderDTO;
import com.luxuryproductsholding.api.dto.OrderItemDTO;
import com.luxuryproductsholding.api.dto.UsedGiftcardDTO;
import com.luxuryproductsholding.api.models.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.web.server.ResponseStatusException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class OrderDAOTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderDAO orderDAO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllOrdersByUserIdWithItemsShouldReturnOrderDTOListWithAllOrdersFromAUser() {
        // Arrange
        Long userId = 1L;

        // Mock user
        CustomUser user = new CustomUser();
        user.setUserId(userId);

        // Mock product
        Product product = new Product();
        product.setProductId(101L);
        product.setName("Test Product");
        product.setGiftcard(false);

        // Mock variant
        Variant variant = new Variant();
        variant.setVariantId(201L);

        // Mock order item
        OrderItem item = new OrderItem();
        item.setOrderItemId(301L);
        item.setQuantity(2);
        item.setSubtotal(59.99);
        item.setProduct(product);
        item.setVariant(variant);
        item.setRetour(false);

        // Mock giftcard
        Giftcard giftcard = new Giftcard();
        giftcard.setCode("GC100");

        UsedGiftcard usedGiftcard = new UsedGiftcard();
        usedGiftcard.setGiftcard(giftcard);
        usedGiftcard.setAmountUsed(20.0);

        // Mock order
        Order order = new Order();
        order.setOrderId(401L);
        order.setTotalPrice(100.0);
        order.setDate("2024-06-01");
        order.setStatus("Completed");
        order.setRetour(true);
        order.setUser(user);
        order.setOrderItems(List.of(item));
        order.setUsedGiftcards(List.of(usedGiftcard));

        item.setOrder(order);
        usedGiftcard.setOrder(order);

        // Mock repository
        when(orderRepository.findByUserUserId(userId)).thenReturn(Optional.of(List.of(order)));

        // Act
        List<OrderDTO> result = orderDAO.getAllOrdersByUserIdWithItems(userId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        OrderDTO dto = result.get(0);
        assertEquals(order.getOrderId(), dto.orderId);
        assertEquals(order.getTotalPrice(), dto.totalPrice);
        assertEquals(order.getStatus(), dto.status);
        assertTrue(dto.retour);
        assertEquals(1, dto.orderItems.size());

        OrderItemDTO itemDTO = dto.orderItems.get(0);
        assertEquals(product.getProductId(), itemDTO.productId);
        assertEquals(product.getName(), itemDTO.productName);
        assertEquals(variant.getVariantId(), itemDTO.variantId);

        assertEquals(1, dto.usedGiftcards.size());
        UsedGiftcardDTO giftcardDTO = dto.usedGiftcards.get(0);
        assertEquals("GC100", giftcardDTO.giftcardCode);
        assertEquals(20.0, giftcardDTO.amountUsed);

        verify(orderRepository).findByUserUserId(userId);
    }

    @Test
    void testGetAllOrdersByUserIdWithItemsWhenNoOrdersShouldThrow404() {
        Long userId = 99L;
        when(orderRepository.findByUserUserId(userId)).thenReturn(Optional.of(Collections.emptyList()));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderDAO.getAllOrdersByUserIdWithItems(userId)
        );

        assertEquals("404 NOT_FOUND \"No orders found for user id 99\"", exception.getMessage());
    }
}
