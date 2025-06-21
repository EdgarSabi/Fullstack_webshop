package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.models.Giftcard;
import com.luxuryproductsholding.api.models.Variant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GiftcardRepository extends JpaRepository<Giftcard, Long> {
    boolean existsByCode(String code);
    Optional<Giftcard> findByCode(String code);
    List<Giftcard> findByCardUserUserId(Long userId);
    List<Giftcard> findByOwnerUserId(Long ownerId);
//    List<Giftcard> findByProductproductId(Long productId);
    List<Giftcard> findByProduct_ProductId(Long productId);

}
