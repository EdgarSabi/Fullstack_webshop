package com.luxuryproductsholding.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.luxuryproductsholding.api.dao.ProductDAO;
import com.luxuryproductsholding.api.dao.VariantDAO;
import com.luxuryproductsholding.api.dao.VariantRepository;
import com.luxuryproductsholding.api.dto.ProductDTO;
import com.luxuryproductsholding.api.dto.VariantDTO;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.Variant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.hamcrest.Matchers.*;

import static org.junit.jupiter.api.Assertions.*;

class VariantControllerTest {

    private MockMvc mockMvc;

    @Mock
    private VariantDAO variantDAO;

    @Mock
    private ProductDAO productDAO;

    @InjectMocks
    private VariantController variantController;

    private ObjectMapper objectMapper = new ObjectMapper();

    private Product testProduct1;
    private Product testProduct2;

    private Variant testVariant1;
    private Variant testVariant2;
    private Variant testVariant3;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(variantController).build();
        objectMapper.registerModule(new JavaTimeModule()); // For handling LocalDateTime

        // Create testProduct1
        testProduct1 = new Product(
                "Test Product 1",
                "T-Product-1",
                100.0,
                "A test product",
                "Test Brand",
                "2 years",
                7,
                false // isGiftcard = false
        );
        testProduct1.setProductId(1L);

        // Create testProduct2
        testProduct2 = new Product(
                "Test Product 2",
                "T-Product-2",
                200.0,
                "Another test product",
                "Test Brand",
                "2 years",
                9,
                false // isGiftcard = false
        );
        testProduct2.setProductId(2L);

        // Create the attributes for testVariant1
        Map<String, List<String>> testAttributes_1 = new HashMap<>();
        testAttributes_1.put("color", List.of("Yellow"));
        testAttributes_1.put("material", List.of("Gold"));
        testAttributes_1.put("size", List.of("S"));

        // Create testVariant1
        testVariant1 = new Variant(
                "Test Variant 1",
                110.0,
                "EUR",
                7L,
                testProduct1,
                testAttributes_1
        );
        testVariant1.setVariantId(1L);

        // Create the attributes for testVariant2
        Map<String, List<String>> testAttributes_2 = new HashMap<>();
        testAttributes_2.put("color", List.of("Brown"));
        testAttributes_2.put("material", List.of("Silver"));
        testAttributes_2.put("size", List.of("M"));

        // Create testVariant2
        testVariant2 = new Variant(
                "Test Variant 1",
                111.0,
                "EUR",
                3L,
                testProduct1,
                testAttributes_2
        );
        testVariant2.setVariantId(2L);

        // Create the attributes for testVariant3
        Map<String, List<String>> testAttributes_3 = new HashMap<>();
        testAttributes_3.put("color", List.of("Orange"));
        testAttributes_3.put("material", List.of("Copper"));
        testAttributes_3.put("size", List.of("L"));

        // Create testVariant3
        testVariant3 = new Variant(
                "Test Variant 1",
                90.0,
                "EUR",
                11L,
                testProduct2,
                testAttributes_3
        );
        testVariant3.setVariantId(3L);
    }

    @Test
    void getAllExistingTestVariants() throws Exception {
        // Mock DAO to return a list of variants
        List<Variant> mockVariants = List.of(testVariant1, testVariant2, testVariant3);
        when(variantDAO.getAllVariants()).thenReturn(mockVariants);

        // Perform GET /variants and catch and compare JSON response content with expected content
        mockMvc.perform(get("/variants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].variantId", is(testVariant1.getVariantId().intValue())))
                .andExpect(jsonPath("$[0].sku", is(testVariant1.getSku())))
                .andExpect(jsonPath("$[0].price", is(testVariant1.getPrice())))
                .andExpect(jsonPath("$[0].currency", is(testVariant1.getCurrency())))
                .andExpect(jsonPath("$[0].stock", is(testVariant1.getStock().intValue())))
                .andExpect(jsonPath("$[0].productId", is(testVariant1.getProduct().getProductId().intValue())));

        // Verify that the function was called once
        verify(variantDAO, times(1)).getAllVariants();
    }

    @Test
    void getTestVariant1ById1() throws Exception {

        // Mock ID of TestVariant1
        Long mockIdTestVariant1 = testVariant1.getVariantId();

        // Mock the variantDAO response
        when(variantDAO.getVariantById(mockIdTestVariant1)).thenReturn(testVariant1);
        when(variantDAO.convertToDTO(testVariant1)).thenCallRealMethod(); // Assuming convertToDTO is real method

        // Perform GET /variants/1(testVariantId) and catch and compare JSON response content with expected content
        mockMvc.perform(get("/variants/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.variantId", is(1)))
                .andExpect(jsonPath("$.sku", is(testVariant1.getSku())))
                .andExpect(jsonPath("$.price", is(testVariant1.getPrice())))
                .andExpect(jsonPath("$.currency", is(testVariant1.getCurrency())))
                .andExpect(jsonPath("$.stock", is(testVariant1.getStock().intValue())))
                .andExpect(jsonPath("$.productId", is(testVariant1.getProduct().getProductId().intValue())));

        // Verify that the functions were called once
        verify(variantDAO, times(1)).getVariantById(mockIdTestVariant1);
        verify(variantDAO, times(1)).convertToDTO(testVariant1);
    }

    @Test
    void getTestVariants1And2ByTestProduct1() throws Exception {

        // Mock ID of TestProduct1
        Long mockIdTestProduct1 = testProduct1.getProductId();

        // Mock the variantDAO response
        when(variantDAO.getVariantsByProductId(mockIdTestProduct1)).thenReturn(List.of(testVariant1, testVariant2));

        // Perform GET /variants/by/1(testProduct1) and catch and compare JSON response content with expected content
        mockMvc.perform(get("/variants/by/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].variantId", is(testVariant1.getVariantId().intValue())))
                .andExpect(jsonPath("$[1].variantId", is(testVariant2.getVariantId().intValue())));

        // Verify that the function was called once
        verify(variantDAO, times(1)).getVariantsByProductId(mockIdTestProduct1);
    }

    @Test
    void getTestVariant3ByTestProduct2() throws Exception {

        // Mock ID of TestProduct2
        Long mockIdTestProduct2 = testProduct2.getProductId();

        // Mock the variantDAO response
        when(variantDAO.getVariantsByProductId(mockIdTestProduct2)).thenReturn(List.of(testVariant3));

        // Perform GET /variants/by/2(testProduct2) and catch and compare JSON response content with expected content
        mockMvc.perform(get("/variants/by/2"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].variantId", is(testVariant3.getVariantId().intValue())));

        // Verify that the function was called once
        verify(variantDAO, times(1)).getVariantsByProductId(mockIdTestProduct2);
    }

    @Test
    void getAllTestVariantsByTestProductId1() throws Exception {

        // Mock ID of TestProduct1
        Long mockIdTestProduct1 = testProduct1.getProductId();

        // Mock the variantDAO response
        when(variantDAO.getVariantsByProductId(mockIdTestProduct1)).thenReturn(List.of(testVariant1, testVariant2));

        // Perform GET /variants/by/1(testProductId1) and catch and compare JSON response content with expected content
        mockMvc.perform(get("/variants/by/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Verify that the function was called once
        verify(variantDAO, times(1)).getVariantsByProductId(mockIdTestProduct1);
    }

    @Test
    void getAllTestVariantsByTestProductId2() throws Exception {

        // Mock ID of TestProduct2
        Long mockIdTestProduct2 = testProduct2.getProductId();

        // Mock the variantDAO response
        when(variantDAO.getVariantsByProductId(mockIdTestProduct2)).thenReturn(List.of(testVariant3));

        // Perform GET /variants/by/2(testProductId2) and catch and compare JSON response content with expected content
        mockMvc.perform(get("/variants/by/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Verify that the function was called once
        verify(variantDAO, times(1)).getVariantsByProductId(mockIdTestProduct2);
    }

    @Test
    void createTestVariant4() throws Exception {

        // Mock VariantDTO as newTestVariantDTO
        VariantDTO newTestVariantDTO = new VariantDTO(
                null,
                "V4",
                120.0,
                "EUR",
                15L,
                testProduct1.getProductId(),
                Map.of("color", List.of("Blue"), "size", List.of("L"))
        );

        // Mock Variant as newTestVariant
        Variant newTestVariant = new Variant(
                "V4",
                120.0,
                "EUR",
                15L,
                testProduct1,
                newTestVariantDTO.attributes
        );
        newTestVariant.setVariantId(4L);

        // Mock the variantDAO response
        when(variantDAO.createVariant(any(VariantDTO.class))).thenReturn(newTestVariant);

        // Perform POST /variants/create with newVariantDTO as a value
        // and catch and compare JSON response content with expected content
        mockMvc.perform(
                        post("/variants/create")
                                .contentType("application/json")
                                .content(objectMapper.writeValueAsString(newTestVariantDTO))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.variantId", is(4)))
                .andExpect(jsonPath("$.sku", is("V4")));

        // Verify that the function was called once
        verify(variantDAO, times(1)).createVariant(any(VariantDTO.class));
    }

    @Test
    void updateTestVariant1WithNewSkuV1_1() throws Exception {

        // Mock ID of TestVariant1
        Long mockIdTestVariant1 = testVariant1.getVariantId();

        // Mock VariantDTO as testUpdateDTO
        VariantDTO testUpdateDTO = new VariantDTO(
                null,
                "V1_1",
                130.0,
                "EUR",
                20L,
                testProduct1.getProductId(),
                Map.of("color", List.of("White"), "size", List.of("M"))
        );

        // Mock Variant as updatedTestVariant
        Variant updatedTestVariant = new Variant(
                "V1_1",
                130.0,
                "EUR",
                20L,
                testProduct1,
                testUpdateDTO.attributes
        );
        updatedTestVariant.setVariantId(1L);

        // Mock the variantDAO response
        when(variantDAO.updateVariant(eq(mockIdTestVariant1), any(VariantDTO.class))).thenReturn(updatedTestVariant);

        // Perform PUT /variants/update/1(testVariantId1) with updateDTO as a value
        // and catch and compare JSON response content with expected content
        mockMvc.perform(
                        put("/variants/update/1")
                                .contentType("application/json")
                                .content(objectMapper.writeValueAsString(testUpdateDTO))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.variantId", is(1)))
                .andExpect(jsonPath("$.sku", is("V1_1")))
                .andExpect(jsonPath("$.price", is(130.0)))
                .andExpect(jsonPath("$.stock", is(20)));

        // Verify that the function was called once
        verify(variantDAO, times(1)).updateVariant(eq(mockIdTestVariant1), any(VariantDTO.class));
    }

    @Test
    void deleteTestVariant2ById2() throws Exception {

        // Mock ID of TestVariant2
        Long mockIdTestVariant2 = testVariant2.getVariantId();

        // Mock the variantDAO response
        doNothing().when(variantDAO).deleteVariantById(mockIdTestVariant2);

        // Perform DELETE /variants/2(testVariantId2)
        mockMvc.perform(delete("/variants/2"))
                .andExpect(status().isNoContent());

        // Verify that the function was called once
        verify(variantDAO, times(1)).deleteVariantById(mockIdTestVariant2);
    }

    @Test
    void deleteTestVariantsByTestProduct2() throws Exception {

        // Mock ID of TestProduct2
        Long mockIdTestProduct2 = testProduct2.getProductId();

        // Mock the variantDAO response
        when(productDAO.getProductById(mockIdTestProduct2)).thenReturn(testProduct2);
        doNothing().when(variantDAO).deleteVariantByProduct(testProduct2);

        // Perform DELETE /variants/by-product-id/2(testProductId2) and catch and compare JSON response message with expected message
        mockMvc.perform(delete("/variants/by-product-id/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Variant deleted successfully")));

        // Verify that the functions were called once
        verify(productDAO, times(1)).getProductById(mockIdTestProduct2);
        verify(variantDAO, times(1)).deleteVariantByProduct(testProduct2);
    }
}