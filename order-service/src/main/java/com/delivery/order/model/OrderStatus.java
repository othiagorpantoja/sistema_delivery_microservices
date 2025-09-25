package com.delivery.order.model;

public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PREPARING,
    READY_FOR_DELIVERY,
    IN_TRANSIT,
    DELIVERED,
    CANCELLED
}
