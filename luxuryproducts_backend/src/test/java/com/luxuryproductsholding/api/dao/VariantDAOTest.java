package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.dto.ProductDTO;
import com.luxuryproductsholding.api.dto.VariantDTO;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.Variant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VariantDAOTest {

    @Mock
    private VariantRepository variantRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock ImageUrlRepository imageUrlRepository;

    @InjectMocks
    private VariantDAO variantDAO;

    @Mock
    private ProductDAO productDAO;

    private Product testProduct1;
    private Product testProduct2;
    private ProductDTO testProductDTO;

    private Variant testVariant1;
    private Variant testVariant2;
    private Variant testVariant3;
    private VariantDTO testVariantDTO;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);

        // Create a test product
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

        // Create another test product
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

        //
        Map<String, List<String>> testAttributes_1 = new HashMap<>();
        testAttributes_1.put("color", List.of("Yellow"));
        testAttributes_1.put("material", List.of("Gold"));
        testAttributes_1.put("size", List.of("S"));

        // Create a test variant
        testVariant1 = new Variant(
                "Test Variant 1",
                110.0,
                "EUR",
                7L,
                testProduct1,
                testAttributes_1
        );
        testVariant1.setVariantId(1L);

        Map<String, List<String>> testAttributes_2 = new HashMap<>();
        testAttributes_2.put("color", List.of("Brown"));
        testAttributes_2.put("material", List.of("Silver"));
        testAttributes_2.put("size", List.of("M"));

        // Create a test variant
        testVariant2 = new Variant(
                "Test Variant 1",
                111.0,
                "EUR",
                3L,
                testProduct1,
                testAttributes_2
        );
        testVariant2.setVariantId(2L);

        Map<String, List<String>> testAttributes_3 = new HashMap<>();
        testAttributes_3.put("color", List.of("Orange"));
        testAttributes_3.put("material", List.of("Copper"));
        testAttributes_3.put("size", List.of("L"));

        // Create a test variant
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
    void convertToDTO() {
    }

    @Test
    void getAllExistingTestVariants() {
        // Mock the existing variants list
        List<Variant> mockTestVariantsOneTwoAndThree = List.of(testVariant1, testVariant2, testVariant3);

        // Mock the repository response
        when(variantRepository.findAll()).thenReturn(mockTestVariantsOneTwoAndThree);

        // Call the function
        List<Variant> result = variantDAO.getAllVariants();

        // Assert that the result is not null and there are three items in the result list
        assertNotNull(result);
        assertEquals(3, result.size());

        // Validate that all variants, that are in the mockVariants list, are present
        assertTrue(result.contains(testVariant1));
        assertTrue(result.contains(testVariant2));
        assertTrue(result.contains(testVariant3));

        // Verify that the repository function was called once
        verify(variantRepository, times(1)).findAll();
    }

    @Test
    void getTestVariant1ById1() {
        // Mock testVariant1 and the ID of testVariant1
        Variant mockVariant1 = testVariant1;
        Long mockIdTestVariant1 = testVariant1.getVariantId();

        // Mock the repository response
        when(variantRepository.findById(mockIdTestVariant1)).thenReturn(Optional.of(mockVariant1));

        // Call the function
        Variant result = variantDAO.getVariantById(mockIdTestVariant1);

        // Assert that the result is not null and equals mockVariant1
        assertNotNull(result);
        assertEquals(mockVariant1, result);


        // Verify that the repository function was called once
        verify(variantRepository, times(1)).findById(mockIdTestVariant1);
    }

    @Test
    void getTestVariants1And2ByTestProduct1() {

        // Mock ArrayList of testVariant1 and testVariant2
        ArrayList<Variant> mockTestVariantsOneAndTwo = new ArrayList();
        mockTestVariantsOneAndTwo.add(testVariant1);
        mockTestVariantsOneAndTwo.add(testVariant2);

        // Mock the repository response
        when(variantRepository.findByProduct(testProduct1)).thenReturn(Optional.of(mockTestVariantsOneAndTwo));

        // Call the function
        ArrayList<Variant> result = variantDAO.getVariantByProduct(testProduct1);

        // Assert that the result is not null and that mockTestVariantsOneAndTwo contains two items
        assertNotNull(result);
        assertEquals(2, result.size());

        // Validate that all variants, that are in the mockVariants list, are present
        assertTrue(result.contains(testVariant1));
        assertTrue(result.contains(testVariant2));

        // Verify that the repository function was called once
        verify(variantRepository, times(1)).findByProduct(testProduct1);

    }

    @Test
    void getTestVariant3ByTestProduct2() {

        // Mock ArrayList of testVariant3
        ArrayList<Variant> mockTestVariantThree = new ArrayList();
        mockTestVariantThree.add(testVariant3);

        // Mock the repository response
        when(variantRepository.findByProduct(testProduct2)).thenReturn(Optional.of(mockTestVariantThree));

        // Call the function
        ArrayList<Variant> result = variantDAO.getVariantByProduct(testProduct2);

        // Assert that the result is not null and that mockTestVariantThree contains two items
        assertNotNull(result);
        assertEquals(1, result.size());

        // Validate that all variants, that are in the mockVariants list, are present
        assertTrue(result.contains(testVariant3));

        // Verify that the repository function was called once
        verify(variantRepository, times(1)).findByProduct(testProduct2);

    }

    @Test
    void getAllTestVariantsByTestProductId1() {

        // Mock ID of testProduct1 and List of testVariant1 and testVariant2
        Long mockIdTestProduct1 = testProduct1.getProductId();
        List<Variant> mockTestVariantsOneAndTwo = List.of(testVariant1, testVariant2);

        // Mock the repository response
        when(variantRepository.findByProduct_ProductId(mockIdTestProduct1)).thenReturn(Optional.of(mockTestVariantsOneAndTwo));

        // Call the function
        List<Variant> result = variantDAO.getVariantsByProductId(mockIdTestProduct1);

        // Assert that the result is not null and that mockTestVariantsOneAndTwo contains two items
        assertNotNull(result);
        assertEquals(2, result.size());

        // Validate that all variants, that are in the mockVariants list, are present
        assertTrue(result.contains(testVariant1));
        assertTrue(result.contains(testVariant2));

        // Verify that the repository function was called once
        verify(variantRepository, times(1)).findByProduct_ProductId(mockIdTestProduct1);

    }

    @Test
    void getAllTestVariantsByTestProductId2() {

        // Mock ID of testProduct1 and List of testVariant1 and testVariant2
        Long mockIdTestProduct2 = testProduct2.getProductId();
        List<Variant> mockTestVariantThree = List.of(testVariant3);

        // Mock the repository response
        when(variantRepository.findByProduct_ProductId(mockIdTestProduct2)).thenReturn(Optional.of(mockTestVariantThree));

        // Call the function
        List<Variant> result = variantDAO.getVariantsByProductId(mockIdTestProduct2);

        // Assert that the result is not null and that mockTestVariantsOneAndTwo contains two items
        assertNotNull(result);
        assertEquals(1, result.size());

        // Validate that all variants, that are in the mockVariants list, are present
        assertTrue(result.contains(testVariant3));

        // Verify that the repository function was called once
        verify(variantRepository, times(1)).findByProduct_ProductId(mockIdTestProduct2);
    }

    @Test
    void createTestVariant4() {

        // Mock a variantDTO and a Variant with variantId
        VariantDTO testVariantDTO = new VariantDTO(
                null,
                "V4",
                120.0,
                "EUR",
                15L,
                testProduct1.getProductId(),
                Map.of("color", List.of("Black"), "size", List.of("SL"))
        );

        Variant TestVariant = new Variant(
                testVariantDTO.sku,
                testVariantDTO.price,
                testVariantDTO.currency,
                testVariantDTO.stock,
                testProduct1,
                testVariantDTO.attributes
        );
        TestVariant.setVariantId(4L);

        // Mock the repository responses
        when(productRepository.findById(testProduct1.getProductId())).thenReturn(Optional.of(testProduct1));
        when(variantRepository.save(any(Variant.class))).thenReturn(TestVariant);

        // Call the function
        Variant result = variantDAO.createVariant(testVariantDTO);

        // Assert that the result is not null, the variantId from the result is 4L,
        // the sku from the result is V4 and the product from the result is testProduct1
        assertNotNull(result);
        assertEquals(4L, result.getVariantId());
        assertEquals("V4", result.getSku());
        assertEquals(testProduct1, result.getProduct());

        // Verify that the two repository functions were called once
        verify(productRepository, times(1)).findById(testProduct1.getProductId());
        verify(variantRepository, times(1)).save(any(Variant.class));
    }

    @Test
    void deleteTestVariant2ById2() {

        // Mock ID of TestVariant2
        Long mockIdTestVariant2 = testVariant2.getVariantId();

        // Mock the repository response
        when(variantRepository.findById(mockIdTestVariant2)).thenReturn(Optional.of(testVariant2));

        // Call the function
        variantDAO.deleteVariantById(mockIdTestVariant2);

        // Verify that the two repository functions were called once
        verify(variantRepository, times(1)).findById(mockIdTestVariant2);
        verify(variantRepository, times(1)).delete(testVariant2);
    }

    @Test
    void deleteTestVariantsByTestProduct2() {

        // Mock ArrayList with testVariants of testProduct2
        ArrayList<Variant> testVariants = new ArrayList<>();
        testVariants.add(testVariant3);

        // Mock the repository response
        when(variantRepository.findByProduct(testProduct2)).thenReturn(Optional.of(testVariants));

        // Call the function
        variantDAO.deleteVariantByProduct(testProduct2);

        // Verify that the two repository functions were called once
        verify(variantRepository, times(1)).findByProduct(testProduct2);
        verify(variantRepository, times(1)).delete(testVariant3);
    }

    @Test
    void updateTestVariant1WithNewSkuV1_1() {

        // Mock an ID of testVariant1 and updateTestVariantDTO
        Long mockIdTestVariant1 = testVariant1.getVariantId();

        VariantDTO updateTestVariantDTO = new VariantDTO(
                null,
                "V1_1",
                130.0,
                "EUR",
                20L,
                testProduct1.getProductId(),
                Map.of("color", List.of("White"), "size", List.of("M"))
        );

        // Mock the repository responses
        when(variantRepository.findById(mockIdTestVariant1)).thenReturn(Optional.of(testVariant1));
        when(productRepository.findById(testProduct1.getProductId())).thenReturn(Optional.of(testProduct1));
        when(variantRepository.save(any(Variant.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Mock the ProductDAO response for the getProductById function and
        // create a new instance of the mock VariantDAO so the mock ProductDAO is accessed in this test
        // instead of the not-mock ProductDAO
        when(productDAO.getProductById(testProduct1.getProductId())).thenReturn((testProduct1));
        variantDAO = new VariantDAO(variantRepository, productRepository, productDAO);

        // Call the function
        Variant result = variantDAO.updateVariant(mockIdTestVariant1, updateTestVariantDTO);

        // Assert that the result is not null, the sku from the result is V1_1,
        // the price from the result is 130.0, the currency from the result is EUR,
        // the stock from the result is 20L, the product from the result is testProduct1,
        // and the attributes from the result are the same as the attributes in the updateTestVariantDTO
        assertNotNull(result);
        assertEquals("V1_1", result.getSku());
        assertEquals(130.0, result.getPrice());
        assertEquals("EUR", result.getCurrency());
        assertEquals(20L, result.getStock());
        assertEquals(testProduct1, result.getProduct());
        assertEquals(updateTestVariantDTO.attributes, result.getAttributes());

        // Verify that the three repository functions were called once
        verify(variantRepository, times(1)).findById(mockIdTestVariant1);
        verify(productDAO, times(1)).getProductById(testProduct1.getProductId());
        verify(variantRepository, times(1)).save(result);
    }
}