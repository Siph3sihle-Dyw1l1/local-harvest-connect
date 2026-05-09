package com.localharvestconnect.ejbs;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.OrderRepository;
import com.localharvestconnect.repositories.ProduceRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * OrderEJB — Enterprise Bean for order placement transactions.
 *
 * The most critical EJB in the system. Placing an order involves
 * multiple DB operations (insert order + decrement stock). @Transactional
 * ensures both operations succeed or both roll back — no partial updates.
 */
@Component
@Transactional
public class OrderEJB {

    private final OrderRepository   orderRepository;
    private final ProduceRepository produceRepository;
    private final ProduceEJB        produceEJB;

    public OrderEJB(OrderRepository orderRepository,
                    ProduceRepository produceRepository,
                    ProduceEJB produceEJB) {
        this.orderRepository  = orderRepository;
        this.produceRepository = produceRepository;
        this.produceEJB       = produceEJB;
    }

    /**
     * Buyer places an order — INSERT order + UPDATE stock atomically.
     * Mirrors the buyNow / checkoutCart flow from the frontend.
     */
    public Order placeOrder(User buyer, Long produceId, Integer qty,
                            Order.FulfillmentMethod fulfillmentMethod,
                            String contactPhone, String deliveryAddress,
                            String buyerNotes, LocalDate requestedDate) {
        Produce produce = produceRepository.findById(produceId)
                .orElseThrow(() -> new IllegalArgumentException("Produce not found: " + produceId));

        if (!produce.isActive()) throw new IllegalStateException("Produce is no longer available.");
        if (qty == null || qty <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1 kg.");
        }
        if (produce.getQuantityAvailable() < qty)
            throw new IllegalStateException("Insufficient stock. Available: " + produce.getQuantityAvailable());
        if (fulfillmentMethod == null) {
            throw new IllegalArgumentException("Please choose pickup or delivery.");
        }
        if (contactPhone == null || contactPhone.isBlank()) {
            throw new IllegalArgumentException("Please provide a contact phone number.");
        }
        if (fulfillmentMethod == Order.FulfillmentMethod.DELIVERY
                && (deliveryAddress == null || deliveryAddress.isBlank())) {
            throw new IllegalArgumentException("Delivery address is required for delivery orders.");
        }

        BigDecimal total = produce.getPricePerKg().multiply(BigDecimal.valueOf(qty));
        Order order = new Order(
                buyer,
                produce,
                qty,
                total,
                fulfillmentMethod,
                contactPhone.trim(),
                deliveryAddress != null ? deliveryAddress.trim() : null,
                buyerNotes != null ? buyerNotes.trim() : null,
                requestedDate
        );
        Order saved = orderRepository.save(order);

        // Decrement stock atomically in the same transaction
        produceEJB.decrementStock(produceId, qty);
        return saved;
    }

    /**
     * Farmer approves an incoming order — UPDATE status = APPROVED.
     * Mirrors approveOrder() from the frontend.
     */
    public Order approveOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be approved.");
        }
        order.setStatus(Order.OrderStatus.APPROVED);
        order.setResponseDate(LocalDateTime.now());
        return orderRepository.save(order);
    }

    public Order startPreparing(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        if (order.getStatus() != Order.OrderStatus.APPROVED) {
            throw new IllegalStateException("Only approved orders can move to preparation.");
        }
        order.setStatus(Order.OrderStatus.PREPARING);
        return orderRepository.save(order);
    }

    public Order markReady(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        if (order.getStatus() != Order.OrderStatus.PREPARING) {
            throw new IllegalStateException("Only preparing orders can be marked ready.");
        }
        order.setStatus(Order.OrderStatus.READY);
        return orderRepository.save(order);
    }

    public Order confirmFulfilled(Long orderId, User buyer) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        if (!order.getBuyer().getId().equals(buyer.getId())) {
            throw new IllegalStateException("You can only confirm your own orders.");
        }
        if (order.getStatus() != Order.OrderStatus.READY) {
            throw new IllegalStateException("Only ready orders can be confirmed as fulfilled.");
        }
        order.setStatus(Order.OrderStatus.FULFILLED);
        order.setFulfillmentDate(LocalDateTime.now());
        return orderRepository.save(order);
    }

    /**
     * Farmer rejects an incoming order — UPDATE status = REJECTED.
     * Stock is restored since the farmer can't fulfil it.
     * Mirrors rejectFarmerOrder() from the frontend.
     */
    public Order rejectOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        if (order.getStatus() != Order.OrderStatus.PENDING
                && order.getStatus() != Order.OrderStatus.APPROVED) {
            throw new IllegalStateException("Only pending or approved orders can be rejected.");
        }
        order.setStatus(Order.OrderStatus.REJECTED);
        order.setResponseDate(LocalDateTime.now());

        // Restore stock — farmer can't fulfil so quantity goes back
        Produce p = order.getProduce();
        p.setQuantityAvailable(p.getQuantityAvailable() + order.getQuantityRequested());
        p.setActive(true);
        produceRepository.save(p);

        return orderRepository.save(order);
    }

    /**
     * Buyer removes an order from cart (only if still PENDING).
     * Mirrors removeOrder() from the frontend.
     */
    public Order cancelOrder(Long orderId, User buyer) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        if (!order.getBuyer().getId().equals(buyer.getId())) {
            throw new IllegalStateException("You can only cancel your own orders.");
        }
        if (order.getStatus() != Order.OrderStatus.PENDING
                && order.getStatus() != Order.OrderStatus.APPROVED) {
            throw new IllegalStateException("Only pending or approved orders can be cancelled.");
        }

        // Restore stock
        Produce p = order.getProduce();
        p.setQuantityAvailable(p.getQuantityAvailable() + order.getQuantityRequested());
        p.setActive(true);
        produceRepository.save(p);

        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setResponseDate(LocalDateTime.now());
        return orderRepository.save(order);
    }

    /** READ - buyer's active orders. */
    @Transactional(readOnly = true)
    public List<Order> getBuyerPendingOrders(User buyer) {
        return orderRepository.findActiveBuyerOrders(buyer);
    }

    /** READ - all orders placed by a buyer. */
    @Transactional(readOnly = true)
    public List<Order> getBuyerOrders(User buyer) {
        return orderRepository.findByBuyer(buyer);
    }

    /** READ — farmer's incoming orders (all statuses) */
    @Transactional(readOnly = true)
    public List<Order> getFarmerOrders(User farmer) {
        return orderRepository.findByProduceFarmer(farmer);
    }

    /** READ — farmer's pending orders count (for badge) */
    @Transactional(readOnly = true)
    public long countFarmerPending(User farmer) {
        return orderRepository.countPendingByFarmer(farmer);
    }
}
