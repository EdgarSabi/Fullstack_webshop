package com.luxuryproductsholding.api.controller;

import com.luxuryproductsholding.api.dao.OrderDAO;
import com.luxuryproductsholding.api.dao.OrderItemDAO;
import com.luxuryproductsholding.api.dao.OrderRepository;
import com.luxuryproductsholding.api.dao.UserDAO;
import com.luxuryproductsholding.api.dto.OrderDTO;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.models.Order;
import com.luxuryproductsholding.api.models.OrderItem;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
@CrossOrigin(origins = "http://localhost:4200")
public class OrderController {

    private final OrderDAO orderDAO;
    private final OrderItemDAO orderItemDAO;
    private final UserDAO userDAO;
    private final OrderRepository orderRepository;

    public OrderController(OrderDAO orderDAO, OrderItemDAO orderItemDAO, UserDAO userDAO, OrderRepository orderRepository) {
        this.orderDAO = orderDAO;
        this.orderItemDAO = orderItemDAO;
        this.userDAO = userDAO;
        this.orderRepository = orderRepository;
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(this.orderDAO.getAllOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return  ResponseEntity.ok(this.orderDAO.getOrderById(id));
    }


    @GetMapping("/orderItems")
    public ResponseEntity<List<OrderItem>> getAllOrderItems() {
        return ResponseEntity.ok(this.orderItemDAO.getAllOrderItems());
    }

    @GetMapping(params = "userId")
    public ResponseEntity<List<OrderDTO>> getOrdersByUserId(@RequestParam Long userId, Principal principal) {
        String email = principal.getName();
        CustomUser currentUser = userDAO.getUserByEmail(email);

        if (!currentUser.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view your own orders.");
        }
        List<OrderDTO> orders = orderDAO.getAllOrdersByUserIdWithItems(userId);
        return ResponseEntity.ok(orders);
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderDTO orderDTO) {
        Order createdOrder = this.orderDAO.creatOrder(orderDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }

    @PutMapping("/{orderId}")
    public ResponseEntity<Order> updateOrder(
            @PathVariable Long orderId,
            @RequestBody OrderDTO dto
    ) {
        return orderRepository.findById(orderId)
                .map(existingOrder -> {
                    existingOrder.setTotalPrice(dto.totalPrice);
                    existingOrder.setDate(dto.date);
                    existingOrder.setStatus(dto.status);
                    existingOrder.setRetour(dto.retour);

                    Order savedOrder = orderRepository.save(existingOrder);
                    return ResponseEntity.ok(savedOrder);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
