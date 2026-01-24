package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.service.impl.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/order")
    public String postOrder(@RequestParam String googleUserId,
                            @RequestParam Integer planId,
                            @RequestParam String subscriptionId) {

        boolean success = orderService.insertOrder(googleUserId, planId, subscriptionId);
        return success ? "Order placed successfully" : "User not found";
    }
}
