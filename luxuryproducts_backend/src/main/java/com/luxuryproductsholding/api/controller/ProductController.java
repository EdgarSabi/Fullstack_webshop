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


    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam("query") String query) {
        List<Product> products = productDAO.searchProducts(query);
        return ResponseEntity.ok(products);
    }


    @PostMapping("/create")
    public ResponseEntity<Product> createProduct(@RequestBody ProductDTO productDTO) {
        System.out.println("post create product works");
        Product product = this.productDAO.createProduct(productDTO);
        return ResponseEntity.ok(product);
    }


    @PutMapping("/update/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        Product product = this.productDAO.updateProduct(id, productDTO);
        return ResponseEntity.ok(product);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
        productDAO.deleteProductById(id);
//        return ResponseEntity.ok("Product deleted successfully");
        return ResponseEntity.ok(Map.of("message", "Product deleted successfully"));
    }
}
