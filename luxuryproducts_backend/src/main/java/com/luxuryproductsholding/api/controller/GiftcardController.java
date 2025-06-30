package com.luxuryproductsholding.api.controller;

import com.luxuryproductsholding.api.dao.GiftcardDAO;
import com.luxuryproductsholding.api.dao.GiftcardRepository;
import com.luxuryproductsholding.api.dto.GiftcardProductDTO;
import com.luxuryproductsholding.api.models.Giftcard;
import com.luxuryproductsholding.api.services.GiftcardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/giftcards")
@CrossOrigin(origins = "http://localhost:4200")
public class GiftcardController {
    private final GiftcardService giftcardService;
    private final GiftcardRepository giftcardRepository;
    private final GiftcardDAO giftcardDAO;

    public GiftcardController(GiftcardService giftcardService, GiftcardRepository giftcardRepository, GiftcardDAO giftcardDAO) {
        this.giftcardService = giftcardService;
        this.giftcardRepository = giftcardRepository;
        this.giftcardDAO = giftcardDAO;
    }

    @GetMapping
    public ResponseEntity<List<Giftcard>> getAllGiftcards() {
        List<Giftcard> giftcards = giftcardDAO.getAllGiftcards();
        return ResponseEntity.ok(giftcards);
    }

    @PostMapping("/redeem")
    public ResponseEntity<Giftcard> redeemGiftCard(@RequestBody Map<String, Object> request) {

        String code = request.get("code").toString();
        Long userId = Long.parseLong(request.get("userId").toString());

        Giftcard giftCard = giftcardService.executeGiftcardRedemption(code, userId);
        return ResponseEntity.ok(giftCard);

    }


    @GetMapping("/validate")
    public ResponseEntity<Boolean> validateGiftCard(@RequestParam String code) {
        return ResponseEntity.ok(giftcardService.isGiftCardValid(code));
    }

    @GetMapping("/balance/{code}")
    public ResponseEntity<Double> getGiftCardBalance(@PathVariable String code) {
        return ResponseEntity.ok(giftcardService.getGiftCardBalance(code));
    }

    @PostMapping("/update-balance")
    public ResponseEntity<?> updateGiftcardBalance(@RequestBody Map<String, Object> request) {
        String code = request.get("code").toString();
        Double amountUsed = Double.parseDouble(request.get("amountUsed").toString());

        Giftcard updatedCard = giftcardService.updateGiftcardBalance(code, amountUsed);
        return ResponseEntity.ok(updatedCard);
    }


    @GetMapping("/purchased")
    public ResponseEntity<List<Giftcard>> getPurchasedGiftCards(
            @RequestParam Long ownerId) {
        return ResponseEntity.ok(giftcardRepository.findByOwnerUserId(ownerId));
    }

    @GetMapping("/using")
    public ResponseEntity<List<Giftcard>> getGiftCardsInUse(
            @RequestParam Long userId) {
        return ResponseEntity.ok(giftcardRepository.findByCardUserUserId(userId));
    }

    @GetMapping("/all")
    public ResponseEntity<Map<String, List<Giftcard>>> getAllUserGiftCards(
            @RequestParam Long userId) {
        Map<String, List<Giftcard>> giftCards = new HashMap<>();
        giftCards.put("purchased", giftcardRepository.findByOwnerUserId(userId));
        giftCards.put("using", giftcardRepository.findByCardUserUserId(userId));
        return ResponseEntity.ok(giftCards);
    }

    @PostMapping("/create-product")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Giftcard> createGiftcardProduct(
            @RequestBody GiftcardProductDTO giftcardProductDTO) {
        System.out.println("Creating gift card with data: " + giftcardProductDTO);
        Giftcard giftcard = giftcardService.createGiftcardProduct(giftcardProductDTO);
        return ResponseEntity.ok(giftcard);
    }

}
