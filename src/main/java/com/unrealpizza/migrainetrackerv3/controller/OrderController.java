package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.service.impl.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:3000", "https://migrainetracker.ddns.net"})
public class OrderController {

    @PostMapping("Order")
    public void postOrder(@RequestBody String googleUserId,
                          @RequestParam Integer planId,
                          @RequestParam String subscriptionId) {

        OrderService orderService = new OrderService(googleUserId);
        orderService.insertOrder(planId, subscriptionId);
    }
}
