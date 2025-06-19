package com.luxuryproductsholding.api.controller;

import com.luxuryproductsholding.api.dao.ProductDAO;
import com.luxuryproductsholding.api.dao.VariantDAO;
import com.luxuryproductsholding.api.dto.ProductDTO;
import com.luxuryproductsholding.api.dto.VariantDTO;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.Variant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/variants")
@CrossOrigin(origins = "http://localhost:4200")
public class VariantController {

    private final VariantDAO variantDAO;
    private final ProductDAO productDAO;

    public VariantController(VariantDAO variantDAO, ProductDAO productDAO) {
        this.variantDAO = variantDAO;
        this.productDAO = productDAO;
    }

//    @GetMapping
//    public ResponseEntity<List<Variant>> getAllVariants() {
//        return ResponseEntity.ok(this.variantDAO.getAllVariants());
//    }

    @GetMapping
    public ResponseEntity<List<VariantDTO>> getAllVariants() {
        List<Variant> variants = variantDAO.getAllVariants();
        List<VariantDTO> dtos = variants.stream()
                .map(variant -> new VariantDTO(
                        variant.getVariantId(),
                        variant.getSku(),
                        variant.getPrice(),
                        variant.getCurrency(),
                        variant.getStock(),
                        variant.getProduct() != null ? variant.getProduct().getProductId() : null,
                        variant.getAttributes()
                ))
                .toList();
        return ResponseEntity.ok(dtos);
    }

//    @GetMapping("/{id}")
//    public ResponseEntity<Variant> getVariantById(@PathVariable Long id) {
//        return ResponseEntity.ok(this.variantDAO.getVariantById(id));
//    }

    @GetMapping("/{id}")
    public ResponseEntity<VariantDTO> getVariantById(@PathVariable Long id) {
        Variant variant = this.variantDAO.getVariantById(id);
        VariantDTO dto = this.variantDAO.convertToDTO(variant);
        return ResponseEntity.ok(dto);
    }


    @GetMapping(params = "productId")
    public ResponseEntity<List<Variant>> getAllVariantsByProductId(@RequestParam Long productId) {
        return ResponseEntity.ok(this.variantDAO.getVariantsByProductId(productId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Variant>> searchVariants(@RequestParam("query") String query) {
        List<Variant> variants = variantDAO.searchVariants(query);
        return ResponseEntity.ok(variants);
    }

//    @PostMapping
//    public ResponseEntity<String> CreateVariant(@RequestBody VariantDTO variantDTO) {
//        this.variantDAO.createVariant(variantDTO);
//        return ResponseEntity.ok("Created a Variant");
//    }

    @PostMapping("/create")
    public ResponseEntity<Variant> createVariant(@RequestBody VariantDTO variantDTO) {
        System.out.println("post create Variant works");
        Variant variant = this.variantDAO.createVariant(variantDTO);
        return ResponseEntity.ok(variant); //"Created a Variant"
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Variant> updateVariant(@PathVariable Long id, @RequestBody VariantDTO variantDTO) {
        Variant variant = this.variantDAO.updateVariant(id, variantDTO);
        return ResponseEntity.ok(variant);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVariant(@PathVariable Long id) {
        variantDAO.deleteVariantById(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-product-id/{productId}")
    public ResponseEntity<Void> deleteVariantByProduct(@PathVariable Long productId) {
        System.out.println("product received and function 1 in VariantController works");
        System.out.println(productId);
        Product product = productDAO.getProductById(productId);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        else {
            System.out.println("product got from product id");
            System.out.println(product);

            variantDAO.deleteVariantByProduct(product);
        }

        return ResponseEntity.noContent().build();
    }
}
