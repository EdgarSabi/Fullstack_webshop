package com.luxuryproductsholding.api;

import com.luxuryproductsholding.api.controller.RetourController;
import com.luxuryproductsholding.api.dao.RetourDAO;
import com.luxuryproductsholding.api.models.Retour;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class RetourControllerTest {

    @Mock
    private RetourDAO retourDAO;

    @InjectMocks
    private RetourController retourController;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetRetourByIdWithAnExistingRetour() {
        // Arrange
        Long id = 1L;
        Retour retour = new Retour(
                1001L,
                "Alice Smith",
                "alice@example.com",
                "Defective product",
                "2024-06-10",
                "2024-06-15"
        );
        retour.setId(id); // using the setter for ID

        when(retourDAO.getRetourById(id)).thenReturn(retour);

        // Act
        ResponseEntity<Retour> response = retourController.getRetourById(id);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Alice Smith", response.getBody().getName());
        assertEquals("alice@example.com", response.getBody().getEmail());
        assertEquals("Defective product", response.getBody().getDescription());
        assertEquals("2024-06-10", response.getBody().getDateofRetour());
        assertEquals("2024-06-15", response.getBody().getDateofArrival());
    }

    @Test
    public void testGetRetourById_ThatDoesNotExist() {
        // Arrange
        Long id = 999L;
        when(retourDAO.getRetourById(id)).thenReturn(null);

        // Act
        ResponseEntity<Retour> response = retourController.getRetourById(id);

        // Assert
        assertEquals(404, response.getStatusCodeValue());
        assertNull(response.getBody());
    }
}
