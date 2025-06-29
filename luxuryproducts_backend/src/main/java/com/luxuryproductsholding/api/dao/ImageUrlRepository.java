package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.models.ImageUrl;
import com.luxuryproductsholding.api.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImageUrlRepository extends JpaRepository<ImageUrl, Long> {
    List<ImageUrl> findByProduct(Product product);
}
