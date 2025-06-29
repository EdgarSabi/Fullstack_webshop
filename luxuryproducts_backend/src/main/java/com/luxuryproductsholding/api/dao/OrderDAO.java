package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.dto.OrderDTO;
import com.luxuryproductsholding.api.dto.OrderItemDTO;
import com.luxuryproductsholding.api.dto.UsedGiftcardDTO;
import com.luxuryproductsholding.api.models.*;
import com.luxuryproductsholding.api.services.GiftcardService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class OrderDAO {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final VariantRepository variantRepository;
    private final OrderItemRepository orderItemRepository;
    private final GiftcardService giftcardService;
    private final UsedGiftcardRepository usedGiftcardRepository;

    public OrderDAO(OrderRepository orderRepository, UserRepository userRepository,
                    ProductRepository productRepository, VariantRepository variantRepository, OrderItemRepository orderItemRepository,
                    GiftcardService giftcardService, UsedGiftcardRepository usedGiftcardRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.orderItemRepository = orderItemRepository;
        this.giftcardService = giftcardService;
        this.usedGiftcardRepository = usedGiftcardRepository;
    }

    public List<Order> getAllOrders() {
        return this.orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return this.orderRepository.findById(id).get();
    }

    public List<Order> getAllOrdersByUserId(Long userId) {
        Optional<List<Order>> orders = this.orderRepository.findByUserUserId(userId);

        if (orders.get().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No orders found with that user id");
        }
        return orders.get();


    }

    public Order creatOrder(OrderDTO orderDTO) {
        Optional<CustomUser> userOptional = this.userRepository.findById(orderDTO.userId);

        if (userOptional.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with ID: " + orderDTO.userId);
        }

        CustomUser user = userOptional.get();
        Order order = new Order(
                orderDTO.totalPrice,
                orderDTO.date,
                orderDTO.status,
                user
        );
        order = this.orderRepository.save(order);

        for (OrderItemDTO orderItemDTO : orderDTO.orderItems) {
            Optional<Product> productOptional = this.productRepository.findById(orderItemDTO.productId);
            if (productOptional.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found with ID: " + orderItemDTO.productId);
            }

            Product product = productOptional.get();
            Variant variant = null;

            // Only look for a variant if the variantId is not 0 (0 means no variant)
            if (orderItemDTO.variantId != 0) {
                Optional<Variant> variantOptional = this.variantRepository.findById(orderItemDTO.variantId);
                if (variantOptional.isEmpty()) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Variant not found with ID: " + orderItemDTO.variantId);
                }
                variant = variantOptional.get();
            }
            OrderItem orderItem = new OrderItem(orderItemDTO.orderItemId, orderItemDTO.quantity, orderItemDTO.subtotal, order, product, variant, false);


            if (product.isGiftcard()) {
                List<Giftcard> giftcards = new ArrayList<>();
                OrderItem savedOrderItem = orderItemRepository.save(orderItem);

                for (int i = 0; i < orderItemDTO.quantity; i++) {
                    Giftcard giftcard = giftcardService.createGiftcard(
                            product.getProductId(),
                            user.getUserId(),
                            product.getPrice(),
                            savedOrderItem
                    );
                    giftcards.add(giftcard);
                }
                orderItem.setGiftcards(giftcards);
                // Save the order item again to ensure the giftcards association is persisted
                orderItemRepository.save(orderItem);
            }

            if (orderDTO.appliedGiftcardCode != null && orderDTO.giftcardAmount != null) {
                try {
                    Giftcard giftcard = giftcardService.updateGiftcardBalance(
                            orderDTO.appliedGiftcardCode,
                            orderDTO.giftcardAmount
                    );

                    UsedGiftcard usedGiftcard = new UsedGiftcard(giftcard, order, orderDTO.giftcardAmount);
                    usedGiftcardRepository.save(usedGiftcard);
                    order.addUsedGiftcard(usedGiftcard);
                } catch (RuntimeException e) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Gift card error: " + e.getMessage()
                    );
                }
            }

            if (orderDTO.usedGiftcards != null && !orderDTO.usedGiftcards.isEmpty()) {
                for (UsedGiftcardDTO usedGiftcardDTO : orderDTO.usedGiftcards) {
                    try {
                        Giftcard giftcard = giftcardService.updateGiftcardBalance(
                                usedGiftcardDTO.giftcardCode,
                                usedGiftcardDTO.amountUsed
                        );

                        UsedGiftcard usedGiftcard = new UsedGiftcard(giftcard, order, usedGiftcardDTO.amountUsed);
                        usedGiftcardRepository.save(usedGiftcard);
                        order.addUsedGiftcard(usedGiftcard);
                    } catch (RuntimeException e) {
                        throw new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Gift card error: " + e.getMessage()
                        );
                    }
                }
            }



            orderItemRepository.save(orderItem);
        }
        return order;
    }
    public List<OrderDTO> getAllOrdersByUserIdWithItems(Long userId) {
        Optional<List<Order>> optionalOrders = this.orderRepository.findByUserUserId(userId);

        if (optionalOrders.isEmpty() || optionalOrders.get().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No orders found for user id " + userId);
        }

        List<Order> orders = optionalOrders.get();

        return orders.stream().map(order -> {
            List<OrderItemDTO> itemDTOs = order.getOrderItems().stream().map(item -> {
               if (item.getProduct().isGiftcard()) {
                   System.out.println("OrderDAO: Product with id: " + item.getProduct().getProductId() + " is a Giftcard");

                return new OrderItemDTO(
                        item.getOrderItemId(),
                        item.getQuantity(),
                        item.getSubtotal(),
                        item.getProduct().getProductId(),
                        item.getProduct().getName(), // Include product name
                        order.getOrderId(),
                        item.getRetour()
                );
               } else {
                   System.out.println("OrderDAO: Product with id: " + item.getProduct().getProductId() + " is not a Giftcard");
                   Long variantId = null;
                   if (item.getVariant() != null) {
                       variantId = item.getVariant().getVariantId();
                   }

                   return new OrderItemDTO(
                       item.getOrderItemId(),
                       item.getQuantity(),
                       item.getSubtotal(),
                       item.getProduct().getProductId(),
                       item.getProduct().getName(), // Include product name
                       order.getOrderId(),
                       item.getRetour(),
                       variantId
                   );
               }

            }).toList();

            // Convert UsedGiftcard entities to UsedGiftcardDTOs
            List<UsedGiftcardDTO> usedGiftcardDTOs = order.getUsedGiftcards().stream()
                    .map(usedGiftcard -> new UsedGiftcardDTO(
                            usedGiftcard.getGiftcard().getCode(),
                            usedGiftcard.getAmountUsed()
                    ))
                    .toList();

            return new OrderDTO(
                    order.getOrderId(),
                    order.getTotalPrice(),
                    order.getDate(),
                    order.getStatus(),
                    order.getUser().getUserId(),
                    itemDTOs,
                    order.getRetour(),
                    usedGiftcardDTOs
            );
        }).toList();

    }


}
