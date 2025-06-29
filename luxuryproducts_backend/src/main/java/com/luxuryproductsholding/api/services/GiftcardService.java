package com.luxuryproductsholding.api.services;

import com.luxuryproductsholding.api.dao.GiftcardRepository;
import com.luxuryproductsholding.api.dao.ImageUrlRepository;
import com.luxuryproductsholding.api.dao.ProductRepository;
import com.luxuryproductsholding.api.dao.UserRepository;
import com.luxuryproductsholding.api.dao.UsedGiftcardRepository;
import com.luxuryproductsholding.api.dto.GiftcardDTO;
import com.luxuryproductsholding.api.dto.GiftcardProductDTO;
import com.luxuryproductsholding.api.dto.ImageUrlDTO;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.models.Giftcard;
import com.luxuryproductsholding.api.models.ImageUrl;
import com.luxuryproductsholding.api.models.OrderItem;
import com.luxuryproductsholding.api.models.Product;
import com.luxuryproductsholding.api.models.UsedGiftcard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class GiftcardService {
    private final String GiftCardCharacters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private final int GiftCardLength = 12;
    private final SecureRandom random = new SecureRandom();

    private final GiftcardRepository giftcardRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ImageUrlRepository imageUrlRepository;
    private final UsedGiftcardRepository usedGiftcardRepository;

    @Autowired
    public GiftcardService(GiftcardRepository giftcardRepository, UserRepository userRepository, 
                          ProductRepository productRepository, ImageUrlRepository imageUrlRepository,
                          UsedGiftcardRepository usedGiftcardRepository) {
        this.giftcardRepository = giftcardRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.imageUrlRepository = imageUrlRepository;
        this.usedGiftcardRepository = usedGiftcardRepository;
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

        CustomUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        giftCard.setCardUser(user);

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
        System.out.println("Attempting to redeem gift card with code: " + code + " for user ID: " + userId);

        // Validate the giftcard and set the cardUser
        Giftcard giftCard = validateAndUseGiftCard(code, userId);
        System.out.println("Gift card validated successfully. Current owner will be changed.");

        // Change owner but don't modify the balance
        changeOwner(giftCard, userId);
        System.out.println("Gift card ownership changed to user ID: " + userId);

        Giftcard savedGiftCard = giftcardRepository.save(giftCard);
        System.out.println("Gift card successfully saved after redemption. New owner: " + savedGiftCard.getCardUser());

        return savedGiftCard;
    }

    public Giftcard updateGiftcardBalance(String code, Double amountUsed) {
        System.out.println("Updating balance for gift card with code: " + code + ". Amount used: " + amountUsed);

        Giftcard giftCard = giftcardRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Gift card not found"));

        if (giftCard.getExpiryDate() != null && giftCard.getExpiryDate().isBefore(LocalDateTime.now())) {
            System.out.println("Gift card has expired.");
            throw new RuntimeException("Gift card has expired");
        }

        if (!giftCard.isActive() && giftCard.getCurrentBalance() > 0) {
            System.out.println("Gift card is not active but has a balance.");
            throw new RuntimeException("Gift card is not active. Please check if it has been used or deactivated.");
        }

        Double newBalance = giftCard.getCurrentBalance() - amountUsed;
        System.out.println("New balance calculated: " + newBalance);

        giftCard.setCurrentBalance(newBalance);

        if (newBalance <= 0) {
            giftCard.setActive(false);
            giftCard.setCurrentBalance(0.0);
            System.out.println("Gift card balance is depleted. Marking as inactive.");
        }

        Giftcard updatedGiftCard = giftcardRepository.save(giftCard);
        System.out.println("Gift card balance updated and saved. Current balance: " + updatedGiftCard.getCurrentBalance());

        return updatedGiftCard;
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
        System.out.println("Retrieving balance for gift card with code: " + code);

        Double balance = giftcardRepository.findByCode(code)
                .map(Giftcard::getCurrentBalance)
                .orElseThrow(() -> {
                    System.out.println("Gift card not found.");
                    return new RuntimeException("Gift card not found");
                });

        System.out.println("Gift card balance: " + balance);
        return balance;
    }


    public GiftcardDTO convertToDTO(Giftcard giftcard) {
        return new GiftcardDTO(
                giftcard.getId(),
                giftcard.getCurrentBalance(),
                giftcard.getExpiryDate(),
                giftcard.isActive(),
                giftcard.getProduct().getProductId(),
                giftcard.getProduct().getName()
        );
    }

    public Giftcard createGiftcardProduct(GiftcardProductDTO giftcardProductDTO) {
        // Create the product
        Product product = new Product(
                giftcardProductDTO.name,
                "GC-" + System.currentTimeMillis(), // Generate a unique manufacturer code
                giftcardProductDTO.price,
                giftcardProductDTO.description,
                giftcardProductDTO.brand,
                giftcardProductDTO.warranty,
                giftcardProductDTO.amount,
                true // isGiftcard = true
        );

        product = productRepository.save(product);

        // Add images if provided
        if (giftcardProductDTO.imageUrlDTO != null && !giftcardProductDTO.imageUrlDTO.isEmpty()) {
            for (ImageUrlDTO imageUrlDTO : giftcardProductDTO.imageUrlDTO) {
                ImageUrl imageUrl = new ImageUrl(imageUrlDTO.imageUrl, product);
                imageUrlRepository.save(imageUrl);
            }
        } else {
            // Add default gift card image if no image is provided
            ImageUrl imageUrl = new ImageUrl("https://i.ibb.co/j990fn7P/LegeGC.png", product);
            imageUrlRepository.save(imageUrl);
        }

        // Get the admin user
        CustomUser admin = userRepository.findByEmail("admin@mail.com");
        if (admin == null) {
            throw new RuntimeException("Admin user not found");
        }

        // Create the gift card
        String code = generateUniqueGCCode();

        Giftcard giftcard = new Giftcard();
        giftcard.setCode(code);
        // Always use price as the initial balance
        giftcard.setOriginalAmount(giftcardProductDTO.price);
        giftcard.setCurrentBalance(giftcardProductDTO.price);
        // Always set expiry date to 2 years from now
        giftcard.setExpiryDate(LocalDateTime.now().plusYears(2));
        giftcard.setProduct(product);
        giftcard.setOwner(admin);
        giftcard.setActive(true);

        // Save the gift card
        return giftcardRepository.save(giftcard);
    }


}
