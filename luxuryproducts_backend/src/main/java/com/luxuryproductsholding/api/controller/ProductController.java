package com.luxuryproductsholding.api.controller;

import com.luxuryproductsholding.api.dao.ProductDAO;
import com.luxuryproductsholding.api.dao.ProductSpecificationsDAO;
import com.luxuryproductsholding.api.dao.VariantDAO;
import com.luxuryproductsholding.api.dto.ProductDTO;
import com.luxuryproductsholding.api.models.Product;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/products")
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
    public ResponseEntity<Product> getProductById(@PathVariable Long id) { // ProductDTO
//        Product product = this.productDAO.getProductById(id);
//        ProductDTO dto = this.productDAO.mapToProductDTO(product);
//        return ResponseEntity.ok(dto);
        return ResponseEntity.ok(this.productDAO.getProductById(id));
    }


//    @GetMapping(params = "categoryId")
//    public ResponseEntity<List<Product>> getAllProductsByCategoryId(@RequestParam Long categoryId) {
//        return ResponseEntity.ok(this.productDAO.getProductsByCategoryId(categoryId));
//    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam("query") String query) {
        List<Product> products = productDAO.searchProducts(query);
        return ResponseEntity.ok(products);
    }

    @PostMapping("/create")
    public ResponseEntity<Product> createProduct(@RequestBody ProductDTO productDTO) {
        System.out.println("post create product works");
    Product product = this.productDAO.createProduct(productDTO);
        return ResponseEntity.ok(product); //"Created a Product"
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        Product product = this.productDAO.updateProduct(id, productDTO);
        return ResponseEntity.ok(product);
    }

    @PostMapping("/test")
    public ResponseEntity<String> testPost() {
        return ResponseEntity.ok("POST route works");
    }

//    Suggestion for making the front-end able to process the created product data immediately
//
//    @PostMapping
//    public ResponseEntity<ProductDTO> createProduct(@RequestBody ProductDTO product) {
//        ProductDTO created = this.productDAO.createProduct(product);
//        return ResponseEntity.ok(created);
//    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productDAO.deleteProductById(id);
        return ResponseEntity.noContent().build();
    }

}
