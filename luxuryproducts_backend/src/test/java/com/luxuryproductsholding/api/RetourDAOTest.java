package com.luxuryproductsholding.api;

import com.luxuryproductsholding.api.dao.RetourDAO;
import com.luxuryproductsholding.api.dto.RetourDTO;
import com.luxuryproductsholding.api.models.Retour;
import com.luxuryproductsholding.api.dao.RetourRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class RetourDAOTest {

    @Mock
    private RetourRepository retourRepository;

    @InjectMocks
    private RetourDAO retourDAO;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetAllRetoursBackThatHaveBeenCreated() {
        // Arrange
        Retour retour1 = new Retour(1001L, "Alice", "alice@example.com", "Issue A", "2024-06-01", "2024-06-05");
        Retour retour2 = new Retour(1002L, "Bob", "bob@example.com", "Issue B", "2024-06-02", "2024-06-06");
        when(retourRepository.findAll()).thenReturn(Arrays.asList(retour1, retour2));

        // Act
        List<Retour> retours = retourDAO.getAllRetours();

        // Assert
        assertEquals(2, retours.size());
        assertEquals("Alice", retours.get(0).getName());
        assertEquals("Bob", retours.get(1).getName());
    }

    @Test
    public void testGetRetourByExistingId() {
        // Arrange
        Long id = 1L;
        Retour retour = new Retour(2001L, "Charlie", "charlie@example.com", "Issue C", "2024-06-03", "2024-06-07");
        retour.setId(id);
        when(retourRepository.findById(id)).thenReturn(Optional.of(retour));

        // Act
        Retour foundRetour = retourDAO.getRetourById(id);

        // Assert
        assertNotNull(foundRetour);
        assertEquals("Charlie", foundRetour.getName());
        assertEquals("charlie@example.com", foundRetour.getEmail());
    }

    @Test
    public void testGetRetourByNotExistingId() {
        // Arrange
        Long id = 999L;
        when(retourRepository.findById(id)).thenReturn(Optional.empty());

        // Act
        Retour result = retourDAO.getRetourById(id);

        // Assert
        assertNull(result);
    }

    @Test
    public void testCreateRetourToMakeANewRetour() {
        RetourDTO dto = new RetourDTO(
                3001L,
                "Dana",
                "dana@example.com",
                "Broken item",
                "2024-06-04",
                "2024-06-08"
        );

        // Act
        retourDAO.createRetour(dto);

        // Assert
        ArgumentCaptor<Retour> captor = ArgumentCaptor.forClass(Retour.class);
        verify(retourRepository).save(captor.capture());

        Retour saved = captor.getValue();
        assertEquals("Dana", saved.getName());
        assertEquals("dana@example.com", saved.getEmail());
        assertEquals("Broken item", saved.getDescription());
        assertEquals("2024-06-04", saved.getDateofRetour());
        assertEquals("2024-06-08", saved.getDateofArrival());
        assertEquals(3001L, saved.getOrderId());
    }
}

