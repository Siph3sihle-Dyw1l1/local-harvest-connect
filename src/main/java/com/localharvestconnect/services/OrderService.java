package com.localharvestconnect.services;

import com.localharvestconnect.ejbs.OrderEJB;
import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.User;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * OrderService — Orchestration layer between Controllers and OrderEJB.
 */
@Service
public class OrderService {

    private final OrderEJB orderEJB;

    public OrderService(OrderEJB orderEJB) {
        this.orderEJB = orderEJB;
    }

    /** Buyer places an order (INSERT + stock decrement) */
    public Order placeOrder(User buyer, Long produceId, Integer qty) {
        return orderEJB.placeOrder(buyer, produceId, qty);
    }

    /** Farmer approves an order (UPDATE status) */
    public Order approveOrder(Long orderId) {
        return orderEJB.approveOrder(orderId);
    }

    /** Farmer rejects an order (UPDATE status + restore stock) */
    public Order rejectOrder(Long orderId) {
        return orderEJB.rejectOrder(orderId);
    }

    /** Buyer removes item from cart (DELETE order + restore stock) */
    public void cancelOrder(Long orderId) {
        orderEJB.cancelOrder(orderId);
    }

    /** Buyer: pending cart items */
    public List<Order> getBuyerCart(User buyer) {
        return orderEJB.getBuyerPendingOrders(buyer);
    }

    /** Farmer: all incoming orders */
    public List<Order> getFarmerOrders(User farmer) {
        return orderEJB.getFarmerOrders(farmer);
    }

    /** Farmer: pending order count (for badge) */
    public long countPendingForFarmer(User farmer) {
        return orderEJB.countFarmerPending(farmer);
    }
}
