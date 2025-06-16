package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.models.UsedGiftcard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsedGiftcardRepository extends JpaRepository<UsedGiftcard, Long> {
    List<UsedGiftcard> findByOrderOrderId(Long orderId);
    List<UsedGiftcard> findByGiftcardId(Long giftcardId);
}