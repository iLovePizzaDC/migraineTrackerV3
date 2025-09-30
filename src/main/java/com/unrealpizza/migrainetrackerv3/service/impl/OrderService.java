package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.OrderConnector;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderConnector orderConnector;

    public OrderService(OrderConnector orderConnector) {
        this.orderConnector = orderConnector;
    }

    public boolean insertOrder(String googleUserId, Integer planId, String subscriptionId){
        orderConnector.insertOrder(googleUserId, planId, subscriptionId);

        return true; // TODO add error handling
    }
}
