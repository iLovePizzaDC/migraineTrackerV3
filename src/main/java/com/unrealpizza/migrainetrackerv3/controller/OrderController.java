package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.service.impl.OrderService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

public class OrderController {

    @PostMapping("Order")
    public void postOrder(@RequestBody String googleUserId,
                          @RequestParam Integer planId,
                          @RequestParam String subscriptionId) {

        OrderService orderService = new OrderService(googleUserId);
        orderService.insertOrder(planId, subscriptionId);
    }
}
