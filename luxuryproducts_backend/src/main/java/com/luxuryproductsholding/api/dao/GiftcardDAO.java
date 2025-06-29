package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.models.Giftcard;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Component
public class GiftcardDAO {
    private final GiftcardRepository giftcardRepository;

    public GiftcardDAO(GiftcardRepository giftcardRepository) {
        this.giftcardRepository = giftcardRepository;
    }

    public List<Giftcard> getAllGiftcards() {
        List<Giftcard> giftcards = giftcardRepository.findAll();
        return giftcards;
    }

    public List<Giftcard> getUserGiftCards(Long userId) {
        return giftcardRepository.findByCardUserUserId(userId);
    }

}
