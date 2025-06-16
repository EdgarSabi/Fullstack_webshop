package com.luxuryproductsholding.api.services;

import com.luxuryproductsholding.api.dao.GiftcardRepository;
import com.luxuryproductsholding.api.dao.ProductRepository;
import com.luxuryproductsholding.api.dao.UserRepository;
import com.luxuryproductsholding.api.dto.GiftcardDTO;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.models.Giftcard;
import com.luxuryproductsholding.api.models.OrderItem;
import com.luxuryproductsholding.api.models.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class GiftcardService {
    private final String GiftCardCharacters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private final int GiftCardLength = 12;
    private final SecureRandom random = new SecureRandom();

    private final GiftcardRepository giftcardRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Autowired
    public GiftcardService(GiftcardRepository giftcardRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.giftcardRepository = giftcardRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    public Giftcard createGiftcard(Long productId, Long ownerId, double amount, OrderItem orderItem
    ){
        CustomUser owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        String code = generateUniqueGCCode();

        Giftcard giftcard = new Giftcard();
        giftcard.setCode(code);
        giftcard.setOriginalAmount(amount);
        giftcard.setCurrentBalance(amount);
        giftcard.setExpiryDate(LocalDateTime.now().plusMonths(24));
        giftcard.setProduct(product);
        giftcard.setOwner(owner);
        giftcard.setActive(true);
        giftcard.setOrderItem(orderItem);


        return giftcardRepository.save(giftcard);

    }

    private String generateUniqueGCCode() {
        String code;
        do {
            code = generateGiftcardCode();
        } while (giftcardRepository.existsByCode(code));
        return code;
    }

    private String generateGiftcardCode() {
        StringBuilder stringBuilder = new StringBuilder(GiftCardLength);
        for (int i = 0; i < GiftCardLength; i++) {
            int index = random.nextInt(GiftCardCharacters.length());
            stringBuilder.append(GiftCardCharacters.charAt(index));
        }
        return stringBuilder.toString();
    }

    public void changeOwner(Giftcard giftcard, Long newOwnerId) {
        CustomUser previousOwner = giftcard.getOwner();
        System.out.println("Previous owner ID: " + (previousOwner != null ? previousOwner.getUserId() : "None"));

        CustomUser newOwner = userRepository.findById(newOwnerId)
                .orElseThrow(() -> new RuntimeException("New user not found"));

        System.out.println("New owner ID: " + newOwner.getUserId());

        if (previousOwner != newOwner) {
            giftcard.setOwner(newOwner);
            giftcardRepository.save(giftcard);
            System.out.println("Owner changed successfully. New owner ID: " + giftcard.getOwner().getUserId());
        } else {
            System.out.println("Owner has not changed.");
        }
    }


    public Giftcard executeGiftcardRedemption(String code, Long userId) {
        Giftcard giftCard = giftcardRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Gift card not found"));

        changeOwner(giftCard, userId);

        Double amount = giftCard.getCurrentBalance();
        Double newBalance = giftCard.getCurrentBalance() - amount;
        giftCard.setCurrentBalance(newBalance);

        if(newBalance <= 0) {
            giftCard.setActive(false);
        }

        return giftcardRepository.save(giftCard);
    }


    public Giftcard validateAndUseGiftCard(String code, Long userId) {
        Giftcard giftCard = giftcardRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Gift card not found"));

        if (!giftCard.isActive()) {
            throw new RuntimeException("Gift card is not active");
        }

        if (giftCard.getExpiryDate() != null && giftCard.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Gift card has expired");
        }

        CustomUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (giftCard.getCardUser() == null) {
            giftCard.setCardUser(user);
        }

        return giftCard;
    }

    public Giftcard redeemGiftCard(String code, Long userId) {
        Giftcard giftCard = validateAndUseGiftCard(code, userId);
        Double amount = giftCard.getCurrentBalance();
        Double newBalance = giftCard.getCurrentBalance() - amount;
        giftCard.setCurrentBalance(newBalance);

        if (newBalance <= 0) {
            giftCard.setActive(false);
        }

        changeOwner(giftCard, userId);

        return giftcardRepository.save(giftCard);
    }


    public Giftcard updateGiftcardBalance(String code, Double amountUsed) {
        Giftcard giftCard = giftcardRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Gift card not found"));

        if (giftCard.getExpiryDate() != null && giftCard.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Gift card has expired");
        }

        if (!giftCard.isActive() && giftCard.getCurrentBalance() > 0) {

            throw new RuntimeException("Gift card is not active. Please check if it has been used or deactivated.");
        }

        Double newBalance = giftCard.getCurrentBalance() - amountUsed;

        giftCard.setCurrentBalance(newBalance);

        if (newBalance <= 0) {
            giftCard.setActive(false);
            giftCard.setCurrentBalance(0.0);
        }

        return giftcardRepository.save(giftCard);
    }

    public boolean isGiftCardValid(String code) {
        Optional<Giftcard> giftCardOpt = giftcardRepository.findByCode(code);

        if (giftCardOpt.isEmpty()) {
            return false;
        }

        Giftcard giftCard = giftCardOpt.get();
        return giftCard.isActive()
                && giftCard.getCurrentBalance() > 0
                && (giftCard.getExpiryDate() == null || giftCard.getExpiryDate().isAfter(LocalDateTime.now()));
    }


    public Double getGiftCardBalance(String code) {
        return giftcardRepository.findByCode(code)
                .map(Giftcard::getCurrentBalance)
                .orElseThrow(() -> new RuntimeException("Gift card not found"));
    }


    public GiftcardDTO convertToDTO(Giftcard giftcard) {
        return new GiftcardDTO(
                giftcard.getId(),
                giftcard.getCurrentBalance(),
                giftcard.getExpiryDate(),
                giftcard.isActive(),
                giftcard.getProduct().getId(),
                giftcard.getProduct().getName()
        );
    }

}

