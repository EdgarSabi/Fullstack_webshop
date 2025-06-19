package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.dto.ImageUrlDTO;
import com.luxuryproductsholding.api.dto.ProductDTO;
import com.luxuryproductsholding.api.dto.ProductSpecificationsDTO;
import com.luxuryproductsholding.api.dto.VariantDTO;
import com.luxuryproductsholding.api.models.*;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class ProductDAO {

    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductSpecificationsRepository productSpecificationsRepository;
    private final VariantRepository variantRepository;

    public ProductDAO(ProductRepository productRepository, ProductCategoryRepository productCategoryRepository,
                      ProductSpecificationsRepository productSpecificationsRepository, VariantRepository variantRepository) {
        this.productRepository = productRepository;
        this.productCategoryRepository = productCategoryRepository;
        this.productSpecificationsRepository = productSpecificationsRepository;
        this.variantRepository = variantRepository;
    }

//    public ProductDTO mapToProductDTO(Product product) {
//        List<VariantDTO> variantDTOs = product.getVariants() == null ?
//                List.of() :
//                product.getVariants().stream()
//                        .map(v -> new VariantDTO(
//                                v.getSku(),
//                                v.getColor(),
//                                v.getSize(),
//                                v.getPrice(),
//                                v.getCurrency(),
//                                v.getStock(),
//                                product.getProductId()
//                        ))
//                        .collect(Collectors.toList());
//
////        List<ProductSpecificationsDTO> specsDTOs = product.getProductSpecifications() == null ?
////                List.of() :
////                product.getProductSpecifications().stream()
////                        .map(s -> new ProductSpecificationsDTO(s.getName(), s.getValue()))
////                        .collect(Collectors.toList());
////
////        List<ImageUrlDTO> imageUrlDTOs = product.getImageUrls() == null ?
////                List.of() :
////                product.getImageUrls().stream()
////                        .map(i -> new ImageUrlDTO(i.getImageUrl()))
////                        .collect(Collectors.toList());
//
//        ProductDTO dto = new ProductDTO(
//                product.getName(),
//                product.getManufacturer_code(),
//                product.getPrice(),
//                product.getDescription(),
//                product.getBrand(),
//                product.getWarranty(),
//                product.getAmount(),
//                product.getVariants(),
//                product.getProductCategory() != null ? product.getProductCategory().getCategoryId() : 0L
//        );
//
//        dto.variantDTO = variantDTOs;
////        dto.productSpecificationsDTO = specsDTOs;
////        dto.imageUrlDTO = imageUrlDTOs;
//
//        return dto;
//    }

    public List<Product> getAllProducts() {
        List<Product> allProducts =  this.productRepository.findAll();
        if (allProducts.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };
        return allProducts;

    }

    public Product getProductById(Long id) {
        Optional<Product> product = this.productRepository.findById(id);
        if (product.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };
        return product.get();
    }

//    public List<Product> getProductsByCategoryId(long categoryId) {
//        Optional<List<Product>> products = this.productRepository.findByProductCategoryCategoryId(categoryId);
//        if (products.get().isEmpty()){
//            throw new ResponseStatusException(
//                    HttpStatus.NOT_FOUND, "No tasks found with that category id"
//            );
//        }
//        return products.get();
//    }

    public List<Product> searchProducts(String query) {
        return productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query);
    }

    @Transactional
    public Product createProduct(ProductDTO productDTO) {
//        System.out.println(productDTO.name);
//        System.out.println(productDTO.categoryId);
//        Optional<ProductCategory> productCategory = this.productCategoryRepository.findById(productDTO.categoryId); //productDTO.categoryId
         if (true) { //productCategory.isPresent()
            Product product = new Product(
                    productDTO.name,
                    productDTO.manufacturer_code,
                    productDTO.price,
                    productDTO.description,
                    productDTO.brand,
                    productDTO.warranty,
                    productDTO.amount
//                    productDTO.variant,
//                    productCategory.get()
            );

             product = this.productRepository.save(product);

//             for (ProductSpecificationsDTO specDTO: productDTO.productSpecificationsDTO) {
//                 ProductSpecifications productSpecifications = new ProductSpecifications(specDTO.name, specDTO.value, product);
//                  this.productSpecificationsRepository.save(productSpecifications);
//             }
//             for (VariantDTO variantDTO: productDTO.variantDTO) {
//                 Variant variant = new Variant(variantDTO.sku, variantDTO.color, variantDTO.size, variantDTO.price, variantDTO.currency, variantDTO.stock, product); //, product
//                  this.variantRepository.save(variant);
//             }
//             for (ImageUrlDTO imageUrlDTO: productDTO.imageUrlDTO) {
//                 ImageUrl imageUrl = new ImageUrl(imageUrlDTO.imageUrl, product);
//             }
             return product;

         }
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "coudn't create product"
        );

    }

    public Product updateProduct(long id, ProductDTO productDTO) {
//        Optional<ProductCategory> productCategory = this.productCategoryRepository.findById(productDTO.categoryId); //productDTO.categoryId
//
//        if (productCategory.isEmpty()) {
//            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product category not found with ID: " + productDTO.categoryId);
//        }

        Product product = getProductById(id);

//        ProductCategory productCategory = this.productCategoryRepository.findById(productDTO.categoryId)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product category not found with ID: " + productDTO.categoryId));




        product.setName(productDTO.name);
        product.setManufacturer_code(productDTO.manufacturer_code);
        product.setPrice(productDTO.price);
        product.setDescription(productDTO.description);
        product.setBrand(productDTO.brand);
        product.setWarranty(productDTO.warranty);
        product.setAmount(productDTO.amount);
//        product.setProductCategory(productCategory);


//        if (productDTO.categoryId != null) {
//            Category category = categoryDAO.getCategoryById(productDTO.categoryId);
//            product.setCategory(category);
//        }

        return productRepository.save(product);
    }

//    @Transactional
//    public Product updateProduct(long id, ProductDTO productDTO) {
//        productDAO.updateProduct(id, productDTO);
//
//        for (VariantDTO variantDTO : productDTO.variants) {
//            variantDTO.productId = id;
//
//            if (variantDTO.id == null) {
//                variantDAO.createVariant(variantDTO);
//                continue;
//            }
//
//            variantDAO.updateVariant(variantDTO.id, variantDTO);
//        }
//
//        return productDAO.getProductById(id);
//    }


    public void deleteProductById(Long id) {
        Product product = getProductById(id);
        this.productRepository.delete(product);
    }

}
