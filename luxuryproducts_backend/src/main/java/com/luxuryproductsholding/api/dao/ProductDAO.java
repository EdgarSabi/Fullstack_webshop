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
//        Optional<ProductCategory> productCategory = this.productCategoryRepository.findById(productDTO.categoryId);

        if (existingProductOpt.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found"
            );
        }

        Product existingProduct = getProductById(productId);

        existingProduct.setName(productDTO.name);
        existingProduct.setManufacturer_code(productDTO.manufacturer_code);
        existingProduct.setPrice(productDTO.price);
        existingProduct.setDescription(productDTO.description);
        existingProduct.setBrand(productDTO.brand);
        existingProduct.setWarranty(productDTO.warranty);
        existingProduct.setAmount(productDTO.amount);
        existingProduct.setGiftcard(productDTO.isGiftcard);

        this.productRepository.save(existingProduct);

        // Clear existing specifications and add new ones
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

        // Clear existing image URLs and add new ones
        List<ImageUrl> existingImages = this.imageUrlRepository.findByProduct(existingProduct);
        for (ImageUrl image : existingImages) {
            this.imageUrlRepository.delete(image);
        }

        if (productDTO.imageUrlDTO != null) {
            for (ImageUrlDTO imageUrlDTO: productDTO.imageUrlDTO) {
                ImageUrl imageUrl = new ImageUrl(imageUrlDTO.imageUrl, existingProduct);
                this.imageUrlRepository.save(imageUrl);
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

        // Special handling for gift cards
        if (product.isGiftcard()) {
            // First, clear any giftcards associated with this product
            if (product.getGiftcards() != null) {
                product.getGiftcards().clear();
            }

            // Ensure variants is initialized to avoid null pointer
            if (product.getVariants() == null) {
                product.setVariants(List.of());
            }
        }

        this.productRepository.delete(product);
    }

}
