package com.luxuryproductsholding.api;

import com.luxuryproductsholding.api.dao.GiftcardRepository;
import com.luxuryproductsholding.api.dao.ProductRepository;
import com.luxuryproductsholding.api.dao.UserRepository;
import com.luxuryproductsholding.api.models.*;
import com.luxuryproductsholding.api.services.GiftcardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GiftcardServiceTest {

    @Mock
    private GiftcardRepository giftcardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private GiftcardService giftcardService;

    private CustomUser user;
    private Product product;
    private OrderItem orderItem;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        user = new CustomUser();
        user.setUserId(1L);
        product = new Product();
        product.setProductId(1L);
        product.setName("Test Product");
        orderItem = new OrderItem();
    }

    @Test
    public void testCreateGiftcard_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(giftcardRepository.existsByCode(anyString())).thenReturn(false);
        when(giftcardRepository.save(any(Giftcard.class))).thenAnswer(i -> i.getArguments()[0]);

        Giftcard giftcard = giftcardService.createGiftcard(1L, 1L, 100.0, orderItem);

        assertEquals(100.0, giftcard.getCurrentBalance());
        assertEquals(product, giftcard.getProduct());
        assertEquals(user, giftcard.getOwner());
        assertTrue(giftcard.isActive());
        assertNotNull(giftcard.getExpiryDate());
    }



    @Test
    public void testRedeemGiftCard_Success() {
        Giftcard giftcard = new Giftcard();
        giftcard.setCode("ABC123");
        giftcard.setCurrentBalance(50.0);
        giftcard.setActive(true);
        giftcard.setExpiryDate(LocalDateTime.now().plusDays(1));
        giftcard.setOwner(user);

        when(giftcardRepository.findByCode("ABC123")).thenReturn(Optional.of(giftcard));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(giftcardRepository.save(any(Giftcard.class))).thenAnswer(i -> i.getArguments()[0]);

        Giftcard redeemed = giftcardService.redeemGiftCard("ABC123", 1L);

        assertEquals(0.0, redeemed.getCurrentBalance());
        assertFalse(redeemed.isActive());
    }

    @Test
    void generateGiftcardCode_shouldGenerateRandomCodeOfCorrectLength() {
        CustomUser mockUser = new CustomUser();
        mockUser.setUserId(1L);

        Product mockProduct = new Product();
        mockProduct.setProductId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(productRepository.findById(1L)).thenReturn(Optional.of(mockProduct));
        when(giftcardRepository.existsByCode(anyString())).thenReturn(false);
        when(giftcardRepository.save(any(Giftcard.class))).thenAnswer(i -> i.getArgument(0));

        OrderItem mockOrderItem = new OrderItem();
        Giftcard giftcard = giftcardService.createGiftcard(1L, 1L, 50.0, mockOrderItem);

        assertNotNull(giftcard.getCode());
        assertEquals(12, giftcard.getCode().length());
        assertTrue(giftcard.getCode().matches("^[A-Z0-9]+$"));
    }

    @Test
    public void testIsGiftCardValid_Valid() {
        Giftcard giftcard = new Giftcard();
        giftcard.setActive(true);
        giftcard.setCurrentBalance(10.0);
        giftcard.setExpiryDate(LocalDateTime.now().plusDays(1));

        when(giftcardRepository.findByCode("VALID123")).thenReturn(Optional.of(giftcard));

        assertTrue(giftcardService.isGiftCardValid("VALID123"));
    }

    @Test
    public void testRedeemGiftCard_InactiveGiftCard_ThrowsException() {
        String code = "INACTIVE123";
        Long userId = 1L;

        Giftcard giftcard = new Giftcard();
        giftcard.setCode(code);
        giftcard.setCurrentBalance(10.0);
        giftcard.setExpiryDate(LocalDate.now().plusDays(5).atStartOfDay());
        giftcard.setActive(false);
        giftcard.setOwner(new CustomUser());

        when(giftcardRepository.findByCode(code)).thenReturn(Optional.of(giftcard));
        when(userRepository.findById(userId)).thenReturn(Optional.of(new CustomUser()));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            giftcardService.redeemGiftCard(code, userId);
        });

        assertEquals("Gift card is not active", exception.getMessage());
    }

    @Test
    public void testRedeemGiftCard_GiftCardNotFound_ThrowsException() {
        String invalidCode = "INVALIDCODE";
        Long userId = 1L;

        when(giftcardRepository.findByCode(invalidCode)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            giftcardService.redeemGiftCard(invalidCode, userId);
        });

        assertEquals("Gift card not found", exception.getMessage());
    }



    @Test
    public void testUpdateGiftcardBalance_DeactivateWhenZero() {
        Giftcard giftcard = new Giftcard();
        giftcard.setCode("ABC123");
        giftcard.setCurrentBalance(20.0);
        giftcard.setActive(true);
        giftcard.setExpiryDate(LocalDateTime.now().plusDays(1));

        when(giftcardRepository.findByCode("ABC123")).thenReturn(Optional.of(giftcard));
        when(giftcardRepository.save(any(Giftcard.class))).thenAnswer(i -> i.getArguments()[0]);

        Giftcard updated = giftcardService.updateGiftcardBalance("ABC123", 20.0);

        assertEquals(0.0, updated.getCurrentBalance());
        assertFalse(updated.isActive());
    }

    @Test
    public void testUpdateGiftcardBalance_PartialUse() {
        Giftcard giftcard = new Giftcard();
        giftcard.setCode("XYZ456");
        giftcard.setCurrentBalance(10000.0);
        giftcard.setActive(true);
        giftcard.setExpiryDate(LocalDateTime.now().plusDays(1));

        when(giftcardRepository.findByCode("XYZ456")).thenReturn(Optional.of(giftcard));
        when(giftcardRepository.save(any(Giftcard.class))).thenAnswer(i -> i.getArguments()[0]);

        Giftcard updated = giftcardService.updateGiftcardBalance("XYZ456", 6699.0);

        assertEquals(3301.0, updated.getCurrentBalance());
        assertTrue(updated.isActive());
    }

    @Test
    public void testExecuteGiftcardRedemption_DoesNotModifyBalance() {
        // Arrange
        Giftcard giftcard = new Giftcard();
        giftcard.setCode("TEST123");
        giftcard.setCurrentBalance(10000.0);
        giftcard.setActive(true);
        giftcard.setExpiryDate(LocalDateTime.now().plusDays(1));
        giftcard.setOwner(new CustomUser());

        CustomUser newOwner = new CustomUser();
        newOwner.setUserId(2L);

        when(giftcardRepository.findByCode("TEST123")).thenReturn(Optional.of(giftcard));
        when(userRepository.findById(2L)).thenReturn(Optional.of(newOwner));
        when(giftcardRepository.save(any(Giftcard.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Giftcard redeemed = giftcardService.executeGiftcardRedemption("TEST123", 2L);

        // Assert
        assertEquals(10000.0, redeemed.getCurrentBalance());
        assertTrue(redeemed.isActive());
        assertEquals(newOwner, redeemed.getOwner());
        assertEquals(newOwner, redeemed.getCardUser());
    }

    @Test
    public void testRedeemGiftCard_DoesNotModifyBalance() {
        // Arrange
        Giftcard giftcard = new Giftcard();
        giftcard.setCode("TEST456");
        giftcard.setCurrentBalance(10000.0);
        giftcard.setActive(true);
        giftcard.setExpiryDate(LocalDateTime.now().plusDays(1));
        giftcard.setOwner(new CustomUser());

        CustomUser newOwner = new CustomUser();
        newOwner.setUserId(2L);

        when(giftcardRepository.findByCode("TEST456")).thenReturn(Optional.of(giftcard));
        when(userRepository.findById(2L)).thenReturn(Optional.of(newOwner));
        when(giftcardRepository.save(any(Giftcard.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Giftcard redeemed = giftcardService.redeemGiftCard("TEST456", 2L);

        // Assert
        assertEquals(10000.0, redeemed.getCurrentBalance());
        assertTrue(redeemed.isActive());
        assertEquals(newOwner, redeemed.getOwner());
    }


}
