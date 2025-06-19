package com.luxuryproductsholding.api.dao;

import com.luxuryproductsholding.api.dto.OrderDTO;
import com.luxuryproductsholding.api.dto.OrderItemDTO;
import com.luxuryproductsholding.api.models.*;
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
    private final VariantRepository variantRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderDAO(OrderRepository orderRepository, UserRepository userRepository,
                    VariantRepository variantRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.variantRepository = variantRepository;
        this.orderItemRepository = orderItemRepository;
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

//    public List<Order> getAllOrdersByUserId(Long userId) {
//        List<Order> orders = this.orderRepository.findByUserUserId(userId);
//        if (orders.isEmpty()) {
//            throw new ResponseStatusException(
//                    HttpStatus.NOT_FOUND, "No orders found with that user id");
//        }
//        return orders;
//    }

//    public void creatOrder(OrderDTO orderDTO) {
//        Optional<CustomUser> user = this.userRepository.findById(orderDTO.userId);
//        if (user.isPresent()) {
//            Order order = new Order(
//                    orderDTO.totalPrice,
//                    orderDTO.date,
//                    orderDTO.status,
//                    user.get()
//            );
//            order = this.orderRepository.save(order);
//            for(OrderItemDTO orderItemDTO: orderDTO.orderItemDTO) {
//                Optional<Product> product = this.productRepository.findById(orderItemDTO.productId);
//                OrderItem orderItem = new OrderItem(orderItemDTO.quantity, orderItemDTO.subtotal, order, product.get());
//                this.orderItemRepository.save(orderItem);
//            }
//
//            return;
//        }
//        throw new ResponseStatusException(
//                HttpStatus.NOT_FOUND, "coudn't create order"
//        );
//    }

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
            Optional<Variant> variantOptional = this.variantRepository.findById(orderItemDTO.variantId);

            if (variantOptional.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Variant not found with ID: " + orderItemDTO.variantId);
            }

            Variant variant = variantOptional.get();
            OrderItem orderItem = new OrderItem(orderItemDTO.orderItemId, orderItemDTO.quantity, orderItemDTO.subtotal, order, variant);
            this.orderItemRepository.save(orderItem);
        }

        return order;
    }

//    public Order creatOrder(OrderDTO orderDTO) {
//        CustomUser user = this.userRepository.findById(orderDTO.userId)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with ID: " + orderDTO.userId));
//
//        // Create new order with basic info and user reference
//        Order order = new Order(orderDTO.totalPrice, orderDTO.date, orderDTO.status, user);
//
//        // Build list of orderItems linked to this order
//        List<OrderItem> orderItems = new ArrayList<>();
//
//        for (OrderItemDTO dto : orderDTO.orderItems) {
//            Variant variant = this.variantRepository.findById(dto.variantId)
//                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Variant not found with ID: " + dto.variantId));
//
//            OrderItem orderItem = new OrderItem(dto.orderItemId, dto.quantity, dto.subtotal, order, variant);
//            orderItems.add(orderItem);
//        }
//
//        // Set orderItems to the order (establish bidirectional relation)
//        order.setOrderItems(orderItems);
//
//        // Save order + cascade save orderItems due to cascade ALL
//        return this.orderRepository.save(order);
//    }


}
