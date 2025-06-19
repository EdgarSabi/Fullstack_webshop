package com.luxuryproductsholding.api.controller;

import com.luxuryproductsholding.api.dao.UsedGiftcardRepository;
import com.luxuryproductsholding.api.models.UsedGiftcard;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/used-giftcards")
@CrossOrigin(origins = "http://localhost:4200")
public class UsedGiftcardController {

    private final UsedGiftcardRepository usedGiftcardRepository;

    public UsedGiftcardController(UsedGiftcardRepository usedGiftcardRepository) {
        this.usedGiftcardRepository = usedGiftcardRepository;
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<UsedGiftcard>> getUsedGiftcardsByOrderId(@PathVariable Long orderId) {
        List<UsedGiftcard> usedGiftcards = usedGiftcardRepository.findByOrderOrderId(orderId);
        return ResponseEntity.ok(usedGiftcards);
    }

    @GetMapping("/giftcard/{giftcardId}")
    public ResponseEntity<List<UsedGiftcard>> getUsedGiftcardsByGiftcardId(@PathVariable Long giftcardId) {
        List<UsedGiftcard> usedGiftcards = usedGiftcardRepository.findByGiftcardId(giftcardId);
        return ResponseEntity.ok(usedGiftcards);
    }
}