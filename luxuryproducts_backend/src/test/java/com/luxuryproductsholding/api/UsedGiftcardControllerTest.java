package com.luxuryproductsholding.api;

import com.luxuryproductsholding.api.controller.UsedGiftcardController;
import com.luxuryproductsholding.api.dao.UsedGiftcardRepository;
import com.luxuryproductsholding.api.models.Giftcard;
import com.luxuryproductsholding.api.models.Order;
import com.luxuryproductsholding.api.models.UsedGiftcard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class UsedGiftcardControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UsedGiftcardRepository usedGiftcardRepository;

    @InjectMocks
    private UsedGiftcardController usedGiftcardController;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(usedGiftcardController).build();
    }

    @Test
    public void testGetUsedGiftcardsByOrderId() throws Exception {
        // Create mock data
        Giftcard giftcard1 = new Giftcard();
        giftcard1.setId(1L);
        giftcard1.setCode("GC123");
        
        Order order = new Order();
        order.setOrderId(1L);
        
        UsedGiftcard usedGiftcard1 = new UsedGiftcard(giftcard1, order, 50.0);
        UsedGiftcard usedGiftcard2 = new UsedGiftcard(giftcard1, order, 25.0);
        
        List<UsedGiftcard> usedGiftcards = Arrays.asList(usedGiftcard1, usedGiftcard2);
        
        // Mock repository method
        when(usedGiftcardRepository.findByOrderOrderId(1L)).thenReturn(usedGiftcards);
        
        // Perform GET request and verify response
        mockMvc.perform(get("/used-giftcards/order/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amountUsed").value(50.0))
                .andExpect(jsonPath("$[1].amountUsed").value(25.0));
        
        System.out.println("[DEBUG_LOG] Test completed successfully");
    }

    @Test
    public void testGetUsedGiftcardsByGiftcardId() throws Exception {
        // Create mock data
        Giftcard giftcard = new Giftcard();
        giftcard.setId(1L);
        giftcard.setCode("GC123");
        
        Order order1 = new Order();
        order1.setOrderId(1L);
        
        Order order2 = new Order();
        order2.setOrderId(2L);
        
        UsedGiftcard usedGiftcard1 = new UsedGiftcard(giftcard, order1, 30.0);
        UsedGiftcard usedGiftcard2 = new UsedGiftcard(giftcard, order2, 20.0);
        
        List<UsedGiftcard> usedGiftcards = Arrays.asList(usedGiftcard1, usedGiftcard2);
        
        // Mock repository method
        when(usedGiftcardRepository.findByGiftcardId(1L)).thenReturn(usedGiftcards);
        
        // Perform GET request and verify response
        mockMvc.perform(get("/used-giftcards/giftcard/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amountUsed").value(30.0))
                .andExpect(jsonPath("$[1].amountUsed").value(20.0));
        
        System.out.println("[DEBUG_LOG] Test completed successfully");
    }
}