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

    /**
     * Buyer places an order (INSERT + stock decrement)
     *
     * @param buyer
     * @param produceId
     * @param qty
     * @return
     */
    public Order placeOrder(User buyer, Long produceId, Integer qty) {
        return orderEJB.placeOrder(buyer, produceId, qty);
    }

    /**
     * Farmer approves an order (UPDATE status)
     *
     * @param orderId
     * @return
     */
    public Order approveOrder(Long orderId) {
        return orderEJB.approveOrder(orderId);
    }

    /**
     * Farmer rejects an order (UPDATE status + restore stock)
     *
     * @param orderId
     * @return
     */
    public Order rejectOrder(Long orderId, String rejectionReason) {
        return orderEJB.rejectOrder(orderId, rejectionReason);
    }

    /**
     * Buyer removes item from cart (DELETE order + restore stock)
     *
     * @param orderId
     */
    public void cancelOrder(Long orderId) {
        orderEJB.cancelOrder(orderId);
    }

    /**
     * Buyer: pending cart items
     *
     * @param buyer
     * @return
     */
    public List<Order> getBuyerCart(User buyer) {
        return orderEJB.getBuyerPendingOrders(buyer);
    }

    /**
     * Farmer: all incoming orders
     *
     * @param farmer
     * @return
     */
    public List<Order> getFarmerOrders(User farmer) {
        return orderEJB.getFarmerOrders(farmer);
    }

    /**
     * Farmer: pending order count (for badge)
     *
     * @param farmer
     * @return
     */
    public long countPendingForFarmer(User farmer) {
        return orderEJB.countFarmerPending(farmer);
    }

    /**
     * Buyer: all orders (pending + approved + rejected + delivered)
     *
     * @param buyer
     * @return
     */
    public List<Order> getAllBuyerOrders(User buyer) {
        return orderEJB.getAllBuyerOrders(buyer);
    }

}
