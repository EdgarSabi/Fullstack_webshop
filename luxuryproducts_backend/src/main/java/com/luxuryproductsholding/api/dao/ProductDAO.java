package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.dto.ImageUrlDTO;
import com.luxuryproductsholding.api.dto.ProductDTO;
import com.luxuryproductsholding.api.dto.ProductSpecificationsDTO;
import com.luxuryproductsholding.api.models.ImageUrl;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.ProductCategory;
import com.luxuryproductsholding.api.models.ProductSpecifications;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Component
public class ProductDAO {

    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductSpecificationsRepository productSpecificationsRepository;
    private final ImageUrlRepository imageUrlRepository;
    private final VariantRepository variantRepository;

    public ProductDAO(ProductRepository productRepository, ProductCategoryRepository productCategoryRepository,
                      ProductSpecificationsRepository productSpecificationsRepository, ImageUrlRepository imageUrlRepository, VariantRepository variantRepository) {
        this.productRepository = productRepository;
        this.productCategoryRepository = productCategoryRepository;
        this.productSpecificationsRepository = productSpecificationsRepository;
        this.imageUrlRepository = imageUrlRepository;
        this.variantRepository = variantRepository;
    }

    public List<Product> getAllProducts() {
        List<Product> allProducts =  this.productRepository.findAll();
        if (allProducts.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return allProducts;

    }

    public Product getProductById(Long id) {
        Optional<Product> product = this.productRepository.findById(id);
        if (product.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return product.get();
    }


    public List<Product> searchProducts(String query) {
        return productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query);
    }

    @Transactional
    public Product createProduct(ProductDTO productDTO) {
         if (true) {
            Product product = new Product(
                    productDTO.name,
                    productDTO.manufacturer_code,
                    productDTO.price,
                    productDTO.description,
                    productDTO.brand,
                    productDTO.warranty,
                    productDTO.amount,
                    productDTO.isGiftcard
            );

             product = this.productRepository.save(product);


             return product;

         }
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "couldn't create product"
        );
    }

    @Transactional
    public Product updateProduct(Long productId, ProductDTO productDTO) {
        Optional<Product> existingProductOpt = this.productRepository.findById(productId);

        if (existingProductOpt.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found"
            );
        }

        Product existingProduct = getProductById(productId);

        boolean wasGiftcard = existingProduct.isGiftcard();

        existingProduct.setName(productDTO.name);
        existingProduct.setManufacturer_code(productDTO.manufacturer_code);
        existingProduct.setPrice(productDTO.price);
        existingProduct.setDescription(productDTO.description);
        existingProduct.setBrand(productDTO.brand);
        existingProduct.setWarranty(productDTO.warranty);
        existingProduct.setAmount(productDTO.amount);

        if (wasGiftcard) {
            existingProduct.setGiftcard(true);
        } else {
            existingProduct.setGiftcard(productDTO.isGiftcard);
        }

        this.productRepository.save(existingProduct);

        List<ProductSpecifications> existingSpecs = this.productSpecificationsRepository.findByProduct(existingProduct);
        for (ProductSpecifications spec : existingSpecs) {
            this.productSpecificationsRepository.delete(spec);
        }

        if (productDTO.productSpecificationsDTO != null) {
            for (ProductSpecificationsDTO specDTO: productDTO.productSpecificationsDTO) {
                ProductSpecifications productSpecifications = new ProductSpecifications(specDTO.name, specDTO.value, existingProduct);
                this.productSpecificationsRepository.save(productSpecifications);
            }
        }

        List<ImageUrl> existingImages = this.imageUrlRepository.findByProduct(existingProduct);

        if (wasGiftcard && (productDTO.imageUrlDTO == null || productDTO.imageUrlDTO.isEmpty())) {
        } else {
            for (ImageUrl image : existingImages) {
                this.imageUrlRepository.delete(image);
            }

            if (productDTO.imageUrlDTO != null) {
                for (ImageUrlDTO imageUrlDTO: productDTO.imageUrlDTO) {
                    ImageUrl imageUrl = new ImageUrl(imageUrlDTO.imageUrl, existingProduct);
                    this.imageUrlRepository.save(imageUrl);
                }
            }
        }

        return existingProduct;
    }


    @Transactional
    public void deleteProductById(Long productId) {
        Optional<Product> productOpt = this.productRepository.findById(productId);

        if (productOpt.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found"
            );
        }

        Product product = productOpt.get();

        // First nullify the product reference in giftcards
        if (product.getGiftcards() != null) {
            product.getGiftcards().forEach(giftcard -> giftcard.setProduct(null));
        }

        // Clear all collections to avoid cascade issues
        if (product.getGiftcards() != null) {
            product.getGiftcards().clear();
        } else {
            product.setGiftcards(List.of());
        }

        if (!product.isGiftcard()) {
            try {
                if (product.getVariants() != null) {
                    product.getVariants().clear();
                } else {
                    product.setVariants(List.of());
                }
            } catch (Exception e) {
                // Silently ignore variant-related errors for giftcards
                System.out.println("Ignoring variant-related error for product: " + product.getProductId());
            }
        }


        if (product.getProductSpecifications() != null) {
            product.getProductSpecifications().clear();
        } else {
            product.setProductSpecifications(List.of());
        }

        if (product.getImageUrls() != null) {
            product.getImageUrls().clear();
        } else {
            product.setImageUrls(List.of());
        }

        // Save the product after clearing all collections
        this.productRepository.save(product);

        // Now delete the product
        this.productRepository.delete(product);
    }

}
