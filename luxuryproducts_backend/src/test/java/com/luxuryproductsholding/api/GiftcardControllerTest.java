package com.luxuryproductsholding.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.luxuryproductsholding.api.controller.GiftcardController;
import com.luxuryproductsholding.api.dao.GiftcardDAO;
import com.luxuryproductsholding.api.dao.GiftcardRepository;
import com.luxuryproductsholding.api.dto.GiftcardProductDTO;
import com.luxuryproductsholding.api.dto.ImageUrlDTO;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.models.Giftcard;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.services.GiftcardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class GiftcardControllerTest {

    private MockMvc mockMvc;

    @Mock
    private GiftcardService giftcardService;

    @Mock
    private GiftcardRepository giftcardRepository;

    @Mock
    private GiftcardDAO giftcardDAO;

    @InjectMocks
    private GiftcardController giftcardController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(giftcardController).build();
        objectMapper.registerModule(new JavaTimeModule()); // For handling LocalDateTime
    }

    @Test
    public void testUpdateGiftcardBalance() throws Exception {
        // Create a mock Giftcard to be returned by the service
        Giftcard mockGiftcard = new Giftcard();
        mockGiftcard.setCode("PDM2JLMUMITJ");
        mockGiftcard.setCurrentBalance(2000.0);

        // Mock the service method to return our mock Giftcard
        when(giftcardService.updateGiftcardBalance(anyString(), anyDouble())).thenReturn(mockGiftcard);

        // Create the request body
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("code", "PDM2JLMUMITJ");
        requestBody.put("amountUsed", 1000.0);

        // Perform the POST request and verify the response
        mockMvc.perform(post("/giftcards/update-balance")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("PDM2JLMUMITJ"))
                .andExpect(jsonPath("$.currentBalance").value(2000.0));

        System.out.println("[DEBUG_LOG] Test completed successfully");
    }

    @Test
    public void testCreateGiftcardProduct_Success() throws Exception {
        // Create a mock Product
        Product mockProduct = new Product();
        mockProduct.setProductId(1L);
        mockProduct.setName("Test Gift Card");
        mockProduct.setPrice(100.0);
        mockProduct.setGiftcard(true);

        // Create a mock Giftcard to be returned by the service
        Giftcard mockGiftcard = new Giftcard();
        mockGiftcard.setId(1L);
        mockGiftcard.setCode("TESTCODE12345");
        mockGiftcard.setOriginalAmount(100.0);
        mockGiftcard.setCurrentBalance(100.0);
        mockGiftcard.setExpiryDate(LocalDateTime.now().plusYears(2));
        mockGiftcard.setActive(true);
        mockGiftcard.setProduct(mockProduct);

        // Create a GiftcardProductDTO for the request
        GiftcardProductDTO giftcardProductDTO = new GiftcardProductDTO();
        giftcardProductDTO.name = "Test Gift Card";
        giftcardProductDTO.description = "A test gift card";
        giftcardProductDTO.price = 100.0;
        giftcardProductDTO.brand = "Test Brand";
        giftcardProductDTO.warranty = "2 years";
        giftcardProductDTO.amount = 10;
        giftcardProductDTO.initialBalance = 100.0;
        giftcardProductDTO.expiryDate = LocalDateTime.now().plusYears(2);
        giftcardProductDTO.imageUrlDTO = new ArrayList<>();

        // Mock the service method to return our mock Giftcard
        when(giftcardService.createGiftcardProduct(any(GiftcardProductDTO.class))).thenReturn(mockGiftcard);

        // Perform the POST request and verify the response
        mockMvc.perform(post("/giftcards/create-product")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(giftcardProductDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.code").value("TESTCODE12345"))
                .andExpect(jsonPath("$.currentBalance").value(100.0))
                .andExpect(jsonPath("$.active").value(true));

        System.out.println("[DEBUG_LOG] Create giftcard product test completed successfully");
    }

    @Test
    public void testCreateGiftcardProduct_NullResponse() throws Exception {
        // Create a GiftcardProductDTO
        GiftcardProductDTO giftcardProductDTO = new GiftcardProductDTO();
        giftcardProductDTO.name = "Test Gift Card";
        giftcardProductDTO.description = "A test gift card";
        giftcardProductDTO.price = 100.0;

        // Mock the service method to return null
        when(giftcardService.createGiftcardProduct(any(GiftcardProductDTO.class))).thenReturn(null);

        // Perform the POST request and verify the response
        // Since the service returns null, we expect a 200 OK with a null body
        mockMvc.perform(post("/giftcards/create-product")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(giftcardProductDTO)))
                .andExpect(status().isOk());

        System.out.println("[DEBUG_LOG] Create giftcard product with null response test completed successfully");
    }

    @Test
    public void testCreateGiftcardProduct_MissingFields() throws Exception {
        // Create a GiftcardProductDTO with minimal fields
        GiftcardProductDTO giftcardProductDTO = new GiftcardProductDTO();
        giftcardProductDTO.name = "Minimal Gift Card";
        // Intentionally leave out other fields to test robustness

        // Create a mock Product
        Product mockProduct = new Product();
        mockProduct.setProductId(2L);
        mockProduct.setName("Minimal Gift Card");
        mockProduct.setPrice(50.0);
        mockProduct.setGiftcard(true);

        // Create a mock Giftcard to be returned by the service
        Giftcard mockGiftcard = new Giftcard();
        mockGiftcard.setId(2L);
        mockGiftcard.setCode("MINIMALCARD123");
        mockGiftcard.setOriginalAmount(50.0);
        mockGiftcard.setCurrentBalance(50.0);
        mockGiftcard.setExpiryDate(LocalDateTime.now().plusYears(2));
        mockGiftcard.setActive(true);
        mockGiftcard.setProduct(mockProduct);

        // Mock the service method to return our mock Giftcard
        when(giftcardService.createGiftcardProduct(any(GiftcardProductDTO.class))).thenReturn(mockGiftcard);

        // Perform the POST request and verify the response
        mockMvc.perform(post("/giftcards/create-product")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(giftcardProductDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.code").value("MINIMALCARD123"))
                .andExpect(jsonPath("$.currentBalance").value(50.0))
                .andExpect(jsonPath("$.active").value(true));

        System.out.println("[DEBUG_LOG] Create giftcard product with missing fields test completed successfully");
    }
}
