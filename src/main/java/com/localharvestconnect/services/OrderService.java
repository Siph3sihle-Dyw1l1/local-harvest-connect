package com.localharvestconnect.services;

import com.localharvestconnect.ejbs.OrderEJB;
import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.User;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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
    public Order placeOrder(User buyer, Long produceId, Integer qty,
                            Order.FulfillmentMethod fulfillmentMethod,
                            String contactPhone, String deliveryAddress,
                            String buyerNotes, LocalDate requestedDate) {
        return orderEJB.placeOrder(
                buyer, produceId, qty, fulfillmentMethod, contactPhone,
                deliveryAddress, buyerNotes, requestedDate
        );
    }

    /** Farmer approves an order (UPDATE status) */
    public Order approveOrder(Long orderId) {
        return orderEJB.approveOrder(orderId);
    }

    public Order startPreparing(Long orderId) {
        return orderEJB.startPreparing(orderId);
    }

    public Order markReady(Long orderId) {
        return orderEJB.markReady(orderId);
    }

    public Order confirmFulfilled(Long orderId, User buyer) {
        return orderEJB.confirmFulfilled(orderId, buyer);
    }

    /** Farmer rejects an order (UPDATE status + restore stock) */
    public Order rejectOrder(Long orderId) {
        return orderEJB.rejectOrder(orderId);
    }

    /** Buyer removes item from cart (DELETE order + restore stock) */
    public Order cancelOrder(Long orderId, User buyer) {
        return orderEJB.cancelOrder(orderId, buyer);
    }

    /** Buyer: pending cart items */
    public List<Order> getBuyerCart(User buyer) {
        return orderEJB.getBuyerPendingOrders(buyer);
    }

    /** Buyer: all orders */
    public List<Order> getBuyerOrders(User buyer) {
        return orderEJB.getBuyerOrders(buyer);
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
