package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.Variant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public interface VariantRepository extends JpaRepository<Variant, Long> {
    Optional<List<Variant>> findByProduct_ProductId(Long productId);
    Optional<Variant> findById(Long id);
    Optional<ArrayList<Variant>> findByProduct(Product product);
    List<Variant> findBySkuContainingIgnoreCase(String sku);
}
