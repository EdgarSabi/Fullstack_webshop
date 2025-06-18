package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.models.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderItemDAO {

    private final VariantRepository variantRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;

    public OrderItemDAO(VariantRepository variantRepository, OrderItemRepository orderItemRepository, OrderRepository orderRepository) {
        this.variantRepository = variantRepository;
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
    }

    public List<OrderItem> getAllOrderItems() {
        return this.orderItemRepository.findAll();
    }

}
