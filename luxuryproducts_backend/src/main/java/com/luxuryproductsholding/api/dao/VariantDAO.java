package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.dto.VariantDTO;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.Variant;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class VariantDAO {

    private final VariantRepository variantRepository;
    private final ProductRepository productRepository;
    private final ProductDAO productDAO;

    public VariantDAO(VariantRepository variantRepository, ProductRepository productRepository, ProductDAO productDAO) {
        this.variantRepository = variantRepository;
        this.productRepository = productRepository;
        this.productDAO = productDAO;
    }

//    public VariantDTO convertToDTO(Variant variant) {
//        return new VariantDTO(
//                variant.getVariantId(),
//                variant.getSku(),
//                variant.getPrice(),
//                variant.getCurrency(),
//                variant.getStock(),
//                variant.getProduct().getProductId(),
////                variant.getProduct() != null ? variant.getProduct().getProductId() : null,
//                variant.getAttributes()
//        );
//    }

//    public VariantDTO convertToDTO(Variant variant) {
//        VariantDTO variantDTO = new VariantDTO(
//                variant.getVariantId(),
//                variant.getSku(),
//                variant.getPrice(),
//                variant.getCurrency(),
//                variant.getStock(),
//                null, // or 0 if productId is int primitive
//                variant.getAttributes()
//        );
//
//        if (variant.getProduct() != null) {
//            variantDTO.setProductId(variant.getProduct().getProductId());
//        }
//
//        return variantDTO;
//    }

    public VariantDTO convertToDTO(Variant variant) {
        Long productId = variant.getProduct() != null ? variant.getProduct().getProductId() : null;

        return new VariantDTO(
                variant.getVariantId(),
                variant.getSku(),
                variant.getPrice(),
                variant.getCurrency(),
                variant.getStock(),
                productId,
                variant.getAttributes()
        );
    }



    public List<Variant> getAllVariants() {
        List<Variant> allVariants =  this.variantRepository.findAll();
        if (allVariants.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };
        return allVariants;

    }

    public Variant getVariantById(Long id) {
        Optional<Variant> variant = this.variantRepository.findById(id);
        if (variant.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };
        return variant.get();
    }

    public ArrayList<Variant> getVariantByProduct(Product product) {
        Optional<ArrayList<Variant>> variants = this.variantRepository.findByProduct(product);
        if (variants.get().isEmpty()) { //.isPresent() check?
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };
        return variants.get();
    }

    public List<Variant> getVariantsByProductId(long productId) {
        Optional<List<Variant>> variants = this.variantRepository.findByProduct_ProductId(productId);
        if (variants.get().isEmpty()){ //.isPresent() check?
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No tasks found with that category id"
            );
        }
        return variants.get();
    }

    public List<Variant> searchVariants(String query) {
        return variantRepository.findBySkuContainingIgnoreCase(query);
    }

    @Transactional
    public Variant createVariant(VariantDTO variantDTO) {
        Optional<Product> product = this.productRepository.findById(variantDTO.productId);
        if (product.isPresent()) {
            Variant variant = new Variant(
                    variantDTO.sku,
                    variantDTO.price,
                    variantDTO.currency,
                    variantDTO.stock,
                    product.get(),
                    variantDTO.attributes
            );

            variant = this.variantRepository.save(variant);
            return variant;

        }
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "coudn't create variant"
        );

    }

    public void deleteVariantById(Long id) {
        Variant variant = getVariantById(id);
        this.variantRepository.delete(variant);
    }

    public void deleteVariantByProduct(Product product) {
        System.out.println("function 2 in VariantDAO has been called and product has been received");
        System.out.println(product);
        ArrayList<Variant> variants = getVariantByProduct(product);
        for (Variant variant : variants) {
            System.out.println(variant);
            this.variantRepository.delete(variant);
        }
    }

    public Variant updateVariant(Long id, VariantDTO variantDTO) {
        Variant variant = getVariantById(id);

        variant.setSku(variantDTO.sku);
        variant.setPrice(variantDTO.price);
        variant.setCurrency(variantDTO.currency);
        variant.setStock(variantDTO.stock);
        variant.setAttributes(variantDTO.attributes);

        if (variantDTO.productId != null) {
            Product product = this.productDAO.getProductById(variantDTO.productId);
            variant.setProduct(product);
        }

        return variantRepository.save(variant);
    }
}
