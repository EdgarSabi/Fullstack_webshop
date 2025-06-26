package com.luxuryproductsholding.api;

import com.luxuryproductsholding.api.dao.*;
import com.luxuryproductsholding.api.models.Giftcard;
import com.luxuryproductsholding.api.models.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ProductDAODeleteTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductCategoryRepository productCategoryRepository;

    @Mock
    private ProductSpecificationsRepository productSpecificationsRepository;

    @Mock
    private ImageUrlRepository imageUrlRepository;

    @Mock
    private VariantRepository variantRepository;

    @InjectMocks
    private ProductDAO productDAO;

    private Product testGiftcardProduct;
    private List<Giftcard> giftcards;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);

        // Create a test giftcard product
        testGiftcardProduct = new Product(
                "Test Giftcard",
                "GC-123",
                50.0,
                "A test giftcard",
                "Test Brand",
                "1 year",
                10,
                true // isGiftcard = true
        );
        testGiftcardProduct.setProductId(1L);

        // Create some giftcards associated with the product
        giftcards = new ArrayList<>();
        Giftcard giftcard1 = new Giftcard(
                "CODE123",
                50.0,
                50.0,
                LocalDateTime.now().plusMonths(12),
                testGiftcardProduct,
                true
        );
        Giftcard giftcard2 = new Giftcard(
                "CODE456",
                50.0,
                50.0,
                LocalDateTime.now().plusMonths(12),
                testGiftcardProduct,
                true
        );
        giftcards.add(giftcard1);
        giftcards.add(giftcard2);

        testGiftcardProduct.setGiftcards(giftcards);
    }

    @Test
    public void testDeleteGiftcardProduct_Success() {
        // Mock the repository methods
        when(productRepository.findById(1L)).thenReturn(Optional.of(testGiftcardProduct));
        
        // Call the method under test
        productDAO.deleteProductById(1L);

        // Verify that the product was saved after clearing the giftcards collection
        verify(productRepository).save(testGiftcardProduct);
        
        // Verify that the product was deleted
        verify(productRepository).delete(testGiftcardProduct);
    }

    @Test
    public void testDeleteNonExistentProduct_ThrowsException() {
        // Mock the repository methods
        when(productRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Call the method under test and verify it throws an exception
        assertThrows(ResponseStatusException.class, () -> {
            productDAO.deleteProductById(999L);
        });
        
        // Verify that the product was not saved or deleted
        verify(productRepository, never()).save(any(Product.class));
        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    public void testDeleteNonGiftcardProduct_Success() {
        // Create a non-giftcard product
        Product nonGiftcardProduct = new Product(
                "Regular Product",
                "REG-123",
                100.0,
                "A regular product",
                "Regular Brand",
                "1 year",
                5,
                false // isGiftcard = false
        );
        nonGiftcardProduct.setProductId(2L);
        
        // Mock the repository methods
        when(productRepository.findById(2L)).thenReturn(Optional.of(nonGiftcardProduct));
        
        // Call the method under test
        productDAO.deleteProductById(2L);
        
        // Verify that the product was saved before deletion
        verify(productRepository).save(nonGiftcardProduct);
        
        // Verify that the product was deleted
        verify(productRepository).delete(nonGiftcardProduct);
    }
}