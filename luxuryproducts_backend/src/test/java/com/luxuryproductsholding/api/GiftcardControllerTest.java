package com.luxuryproductsholding.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.luxuryproductsholding.api.controller.GiftcardController;
import com.luxuryproductsholding.api.models.Giftcard;
import com.luxuryproductsholding.api.services.GiftcardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class GiftcardControllerTest {

    private MockMvc mockMvc;

    @Mock
    private GiftcardService giftcardService;

    @InjectMocks
    private GiftcardController giftcardController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(giftcardController).build();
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
}
