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

    public ProductDAO(ProductRepository productRepository, ProductCategoryRepository productCategoryRepository,
                      ProductSpecificationsRepository productSpecificationsRepository, ImageUrlRepository imageUrlRepository) {
        this.productRepository = productRepository;
        this.productCategoryRepository = productCategoryRepository;
        this.productSpecificationsRepository = productSpecificationsRepository;
        this.imageUrlRepository = imageUrlRepository;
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
        };
        return product.get();
    }

    public List<Product> getProductsByCategoryId(long categoryId) {
        Optional<List<Product>> products = this.productRepository.findByProductCategoryCategoryId(categoryId);
        if (products.get().isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No tasks found with that category id"
            );
        }
        return products.get();
    }

    public List<Product> searchProducts(String query) {
        return productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query);
    }

    @Transactional
    public void createProduct(ProductDTO productDTO) {
        Optional<ProductCategory> productCategory = this.productCategoryRepository.findById(productDTO.categoryId);
         if (productCategory.isPresent()) {
            Product product = new Product(
                    productDTO.name,
                    productDTO.manufacturer_code,
                    productDTO.price,
                    productDTO.description,
                    productDTO.brand,
                    productDTO.warranty,
                    productDTO.amount,
                    productCategory.get(),
                    productDTO.isGiftcard
            );

             product = this.productRepository.save(product);

             if (productDTO.productSpecificationsDTO != null) {
                 for (ProductSpecificationsDTO specDTO: productDTO.productSpecificationsDTO) {
                     ProductSpecifications productSpecifications = new ProductSpecifications(specDTO.name, specDTO.value, product);
                     this.productSpecificationsRepository.save(productSpecifications);
                 }
             }

             if (productDTO.imageUrlDTO != null) {
                 for (ImageUrlDTO imageUrlDTO: productDTO.imageUrlDTO) {
                     ImageUrl imageUrl = new ImageUrl(imageUrlDTO.imageUrl, product);
                     this.imageUrlRepository.save(imageUrl);
                 }
             }
             return;

         }
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "couldn't create product"
        );
    }

    @Transactional
    public void updateProduct(Long productId, ProductDTO productDTO) {
        Optional<Product> existingProductOpt = this.productRepository.findById(productId);
        Optional<ProductCategory> productCategory = this.productCategoryRepository.findById(productDTO.categoryId);

        if (existingProductOpt.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found"
            );
        }

        if (productCategory.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product category not found"
            );
        }

        Product existingProduct = existingProductOpt.get();

        // Update product fields
        existingProduct.setName(productDTO.name);
        existingProduct.setManufacturer_code(productDTO.manufacturer_code);
        existingProduct.setPrice(productDTO.price);
        existingProduct.setDescription(productDTO.description);
        existingProduct.setBrand(productDTO.brand);
        existingProduct.setWarranty(productDTO.warranty);
        existingProduct.setAmount(productDTO.amount);
        existingProduct.setProductCategory(productCategory.get());
        existingProduct.setGiftcard(productDTO.isGiftcard);

        // Save updated product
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
    }

    @Transactional
    public void deleteProduct(Long productId) {
        Optional<Product> productOpt = this.productRepository.findById(productId);

        if (productOpt.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found"
            );
        }

        Product product = productOpt.get();

        // Delete product specifications
        List<ProductSpecifications> specs = this.productSpecificationsRepository.findByProduct(product);
        for (ProductSpecifications spec : specs) {
            this.productSpecificationsRepository.delete(spec);
        }

        // Delete product images
        List<ImageUrl> images = this.imageUrlRepository.findByProduct(product);
        for (ImageUrl image : images) {
            this.imageUrlRepository.delete(image);
        }

        // Delete the product
        this.productRepository.delete(product);
    }

    @Transactional
    public void deleteProduct(Long productId) {
        Optional<Product> productOpt = this.productRepository.findById(productId);

        if (productOpt.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found"
            );
        }

        Product product = productOpt.get();

        List<ProductSpecifications> specs = this.productSpecificationsRepository.findByProduct(product);
        for (ProductSpecifications spec : specs) {
            this.productSpecificationsRepository.delete(spec);
        }

        List<ImageUrl> imageUrls = product.getImageUrls();
        if (imageUrls != null) {
            for (ImageUrl imageUrl : imageUrls) {
                this.imageUrlRepository.delete(imageUrl);
            }
        }

        this.productRepository.delete(product);
    }

}
