package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.OrderConnector;

public class OrderService {

    private final String GOOGLE_USER_ID;

    public OrderService(String googleUserId) {

        this.GOOGLE_USER_ID = googleUserId;
    }

    public void insertOrder(Integer planId, String subscriptionId){

        OrderConnector orderConnector = new OrderConnector(GOOGLE_USER_ID);
        orderConnector.insertOrder(planId, subscriptionId);
    }
}
