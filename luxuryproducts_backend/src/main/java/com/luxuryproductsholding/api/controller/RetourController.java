package com.luxuryproductsholding.api.controller;

import com.luxuryproductsholding.api.dao.RetourDAO;
import com.luxuryproductsholding.api.dto.RetourDTO;
import com.luxuryproductsholding.api.models.Retour;
import com.luxuryproductsholding.api.dao.RetourRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/retours")
@CrossOrigin(origins = "http://localhost:4200")
public class RetourController {

    private final RetourDAO retourDAO;
    private final RetourRepository retourRepository;

    public RetourController(RetourDAO retourDAO, RetourRepository retourRepository) {
        this.retourDAO = retourDAO;
        this.retourRepository = retourRepository;
    }

    @GetMapping
    public ResponseEntity<List<Retour>> getAllRetours() {
        return ResponseEntity.ok(retourDAO.getAllRetours());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Retour> getRetourById(@PathVariable Long id) {
        Retour retour = retourDAO.getRetourById(id);
        if (retour != null) {
            return ResponseEntity.ok(retour);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createRetour(@RequestBody RetourDTO retourDTO) {
        retourDAO.createRetour(retourDTO);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Created a Retour");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
