package com.luxuryproductsholding.api;

import com.luxuryproductsholding.api.dao.*;
import com.luxuryproductsholding.api.dto.ImageUrlDTO;
import com.luxuryproductsholding.api.dto.ProductDTO;
import com.luxuryproductsholding.api.models.ImageUrl;
import com.luxuryproductsholding.api.models.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ProductDAOTest {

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

    private Product testProduct;
    private ProductDTO testProductDTO;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);

        // Create a test product that is a giftcard
        testProduct = new Product(
                "Test Giftcard",
                "GC-123",
                50.0,
                "A test giftcard",
                "Test Brand",
                "1 year",
                10,
                true // isGiftcard = true
        );
        testProduct.setProductId(1L);

        // Create a test ProductDTO with isGiftcard = false (simulating the issue)
        testProductDTO = new ProductDTO(
                "Updated Giftcard",
                "GC-123-updated",
                75.0,
                "An updated test giftcard",
                "Updated Brand",
                "2 years",
                20,
                false // isGiftcard = false (this would normally cause the issue)
        );
    }

    @Test
    public void testUpdateProduct_PreservesGiftcardStatus() {
        // Mock the repository methods
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArguments()[0]);

        // Call the method under test
        Product updatedProduct = productDAO.updateProduct(1L, testProductDTO);

        // Verify that the product was updated but remains a giftcard
        assertEquals("Updated Giftcard", updatedProduct.getName());
        assertEquals("GC-123-updated", updatedProduct.getManufacturer_code());
        assertEquals(75.0, updatedProduct.getPrice());
        assertEquals("An updated test giftcard", updatedProduct.getDescription());
        assertEquals("Updated Brand", updatedProduct.getBrand());
        assertEquals("2 years", updatedProduct.getWarranty());
        assertEquals(20, updatedProduct.getAmount());

        // Most importantly, verify that isGiftcard is still true
        assertTrue(updatedProduct.isGiftcard(), "Product should remain a giftcard after update");

        // Verify that the save method was called
        verify(productRepository).save(updatedProduct);
    }

    @Test
    public void testUpdateProduct_NonGiftcardProduct() {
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

        // Create a DTO that would make it a giftcard
        ProductDTO makeGiftcardDTO = new ProductDTO(
                "Updated Regular Product",
                "REG-123-updated",
                120.0,
                "An updated regular product",
                "Updated Regular Brand",
                "2 years",
                10,
                true // isGiftcard = true (this should be applied since it wasn't a giftcard before)
        );

        // Mock the repository methods
        when(productRepository.findById(2L)).thenReturn(Optional.of(nonGiftcardProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArguments()[0]);

        // Call the method under test
        Product updatedProduct = productDAO.updateProduct(2L, makeGiftcardDTO);

        // Verify that the product was updated and is now a giftcard
        assertEquals("Updated Regular Product", updatedProduct.getName());
        assertTrue(updatedProduct.isGiftcard(), "Non-giftcard product should become a giftcard if DTO specifies it");

        // Verify that the save method was called
        verify(productRepository).save(updatedProduct);
    }

    @Test
    public void testUpdateProduct_PreservesGiftcardImages() {
        // Create a test product that is a giftcard with existing images
        Product giftcardWithImages = new Product(
                "Giftcard With Images",
                "GC-IMG-123",
                50.0,
                "A giftcard with images",
                "Test Brand",
                "1 year",
                10,
                true // isGiftcard = true
        );
        giftcardWithImages.setProductId(3L);

        // Create existing images for the giftcard
        ImageUrl existingImage1 = new ImageUrl("https://example.com/giftcard1.jpg", giftcardWithImages);
        ImageUrl existingImage2 = new ImageUrl("https://example.com/giftcard2.jpg", giftcardWithImages);
        List<ImageUrl> existingImages = Arrays.asList(existingImage1, existingImage2);

        // Create a ProductDTO without images (simulating an update that doesn't include images)
        ProductDTO updateDTO = new ProductDTO(
                "Updated Giftcard Name",
                "GC-IMG-123-updated",
                75.0,
                "Updated description",
                "Updated Brand",
                "2 years",
                20,
                false // isGiftcard = false (this would normally cause the issue)
        );
        // No imageUrlDTO set, simulating an update without images

        // Mock the repository methods
        when(productRepository.findById(3L)).thenReturn(Optional.of(giftcardWithImages));
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArguments()[0]);
        when(imageUrlRepository.findByProduct(giftcardWithImages)).thenReturn(existingImages);

        // Call the method under test
        Product updatedProduct = productDAO.updateProduct(3L, updateDTO);

        // Verify that the product was updated
        assertEquals("Updated Giftcard Name", updatedProduct.getName());
        assertTrue(updatedProduct.isGiftcard(), "Product should remain a giftcard after update");

        // Verify that the save method was called
        verify(productRepository).save(updatedProduct);

        // Most importantly, verify that the existing images were not deleted
        verify(imageUrlRepository, never()).delete(existingImage1);
        verify(imageUrlRepository, never()).delete(existingImage2);
    }
}
