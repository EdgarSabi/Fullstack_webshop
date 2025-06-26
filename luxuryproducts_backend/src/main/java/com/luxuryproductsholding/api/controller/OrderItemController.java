package com.luxuryproductsholding.api.controller;

import com.luxuryproductsholding.api.dao.OrderItemRepository;
import com.luxuryproductsholding.api.dto.OrderItemDTO;
import com.luxuryproductsholding.api.models.OrderItem;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orderitems")
@CrossOrigin(origins = "http://localhost:4200")
public class OrderItemController {

    private final OrderItemRepository orderItemRepository;

    public OrderItemController(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }

    @PutMapping("/{orderItemId}")
    public ResponseEntity<OrderItem> updateOrderItem(
            @PathVariable Long orderItemId,
            @RequestBody OrderItemDTO dto
    ) {
        return orderItemRepository.findById(orderItemId)
                .map(existingItem -> {
                    existingItem.setQuantity(dto.quantity);
                    existingItem.setSubtotal(dto.subtotal);
                    existingItem.setRetour(dto.retour);

                    OrderItem savedItem = orderItemRepository.save(existingItem);
                    return ResponseEntity.ok(savedItem);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}


