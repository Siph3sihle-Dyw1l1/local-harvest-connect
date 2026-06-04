package com.localharvestconnect.services;

import com.localharvestconnect.ejbs.OrderEJB;
import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    private final OrderEJB orderEJB;
    private final UserRepository userRepository;

    public OrderService(OrderEJB orderEJB, UserRepository userRepository) {
        this.orderEJB = orderEJB;
        this.userRepository = userRepository;
    }

    // ── EXISTING METHODS (unchanged) ─────────────────────────────────────────
    public Order placeOrder(User buyer, Long produceId, Integer qty) {
        return orderEJB.placeOrder(buyer, produceId, qty);
    }

    public Order approveOrder(Long orderId) {
        return orderEJB.approveOrder(orderId);
    }

    public Order rejectOrder(Long orderId, String rejectionReason) {
        return orderEJB.rejectOrder(orderId, rejectionReason);
    }

    public void cancelOrder(Long orderId) {
        orderEJB.cancelOrder(orderId);
    }

    public List<Order> getBuyerCart(User buyer) {
        return orderEJB.getBuyerPendingOrders(buyer);
    }

    public List<Order> getFarmerOrders(User farmer) {
        return orderEJB.getFarmerOrders(farmer);
    }

    public long countPendingForFarmer(User farmer) {
        return orderEJB.countFarmerPending(farmer);
    }

    public List<Order> getAllBuyerOrders(User buyer) {
        return orderEJB.getAllBuyerOrders(buyer);
    }

    // ── NEW METHODS for PayFast payment flow ──────────────────────────────────
    /**
     * Called by PaymentController — creates order before redirecting to PayFast
     *
     * @param produceId
     * @param qty
     * @param buyerUsername
     * @return
     */
    public Order createPendingOrder(Long produceId, Integer qty, String buyerUsername) {
        User buyer = userRepository.findByUsername(buyerUsername)
                .orElseThrow(() -> new RuntimeException("Buyer not found: " + buyerUsername));
        return orderEJB.placeOrder(buyer, produceId, qty);
    }

    /**
     * Called by WebhookController — marks order as paid after PayFast confirms
     *
     * @param orderId
     */
    public void markOrderPaid(Long orderId) {
        orderEJB.approveOrder(orderId);
    }
}
