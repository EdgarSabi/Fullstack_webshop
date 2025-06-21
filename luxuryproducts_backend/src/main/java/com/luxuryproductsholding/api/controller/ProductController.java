package com.luxuryproductsholding.api.controller;

import com.luxuryproductsholding.api.dao.ProductDAO;
import com.luxuryproductsholding.api.dao.ProductSpecificationsDAO;
import com.luxuryproductsholding.api.dto.ProductDTO;
import com.luxuryproductsholding.api.models.Product;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/products")
@CrossOrigin(origins = "http://localhost:4200")
public class ProductController {

    private  final ProductDAO productDAO;
    private final ProductSpecificationsDAO productSpecificationsDAO;

    public ProductController(ProductDAO productDAO, ProductSpecificationsDAO productSpecificationsDAO) {
        this.productDAO = productDAO;
        this.productSpecificationsDAO = productSpecificationsDAO;
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(this.productDAO.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(this.productDAO.getProductById(id));
    }


    @GetMapping(params = "categoryId")
    public ResponseEntity<List<Product>> getAllProductsByCategoryId(@RequestParam Long categoryId) {
        return ResponseEntity.ok(this.productDAO.getProductsByCategoryId(categoryId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam("query") String query) {
        List<Product> products = productDAO.searchProducts(query);
        return ResponseEntity.ok(products);
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<Map<String, String>> CreateProduct(@RequestBody ProductDTO productDTO) {
        productDAO.createProduct(productDTO);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Created a Product");
        return ResponseEntity.ok(response);
    }


    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        productDAO.updateProduct(id, productDTO);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Product updated successfully");
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
        productDAO.deleteProduct(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Product deleted successfully");
        return ResponseEntity.ok(response);
    }
}
