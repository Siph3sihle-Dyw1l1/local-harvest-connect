package com.localharvestconnect.ejbs;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.OrderRepository;
import com.localharvestconnect.repositories.ProduceRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * OrderEJB — Enterprise Bean for order placement transactions.
 *
 * The most critical EJB in the system. Placing an order involves multiple DB
 * operations (insert order + decrement stock). @Transactional ensures both
 * operations succeed or both roll back — no partial updates.
 */
@Component
@Transactional
public class OrderEJB {

    private final OrderRepository orderRepository;
    private final ProduceRepository produceRepository;
    private final ProduceEJB produceEJB;

    public OrderEJB(OrderRepository orderRepository,
            ProduceRepository produceRepository,
            ProduceEJB produceEJB) {
        this.orderRepository = orderRepository;
        this.produceRepository = produceRepository;
        this.produceEJB = produceEJB;
    }

    /**
     * Buyer places an order — INSERT order + UPDATE stock atomically.Mirrors
     * the buyNow / checkoutCart flow from the frontend.
     *
     * @param buyer
     * @param produceId
     * @param qty
     * @return
     */
    public Order placeOrder(User buyer, Long produceId, Integer qty) {
        Produce produce = produceRepository.findById(produceId)
                .orElseThrow(() -> new IllegalArgumentException("Produce not found: " + produceId));

        if (!produce.isActive()) {
            throw new IllegalStateException("Produce is no longer available.");
        }
        if (produce.getQuantityAvailable() < qty) {
            throw new IllegalStateException("Insufficient stock. Available: " + produce.getQuantityAvailable());
        }

        BigDecimal total = produce.getPricePerKg().multiply(BigDecimal.valueOf(qty));
        Order order = new Order(buyer, produce, qty, total);
        Order saved = orderRepository.save(order);

        // Decrement stock atomically in the same transaction
        produceEJB.decrementStock(produceId, qty);
        return saved;
    }

    /**
     * Farmer approves an incoming order — UPDATE status = APPROVED.Mirrors
     * approveOrder() from the frontend.
     *
     * @param orderId
     * @return
     */
    public Order approveOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        order.setStatus(Order.OrderStatus.APPROVED);
        order.setResponseDate(LocalDateTime.now());
        return orderRepository.save(order);
    }

    /**
     * Farmer rejects an incoming order — UPDATE status = REJECTED.Stock is
     * restored since the farmer can't fulfil it.Mirrors rejectFarmerOrder()
     * from the frontend.
     *
     * @param orderId
     * @return
     */
    public Order rejectOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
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
     * Buyer removes an order from cart (only if still PENDING).Mirrors
     * removeOrder() from the frontend.
     *
     * @param orderId
     */
    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new IllegalStateException("Can only cancel PENDING orders.");
        }

        // Restore stock
        Produce p = order.getProduce();
        p.setQuantityAvailable(p.getQuantityAvailable() + order.getQuantityRequested());
        produceRepository.save(p);

        orderRepository.delete(order);
    }

    /**
     * READ — buyer's cart (all PENDING orders)
     *
     * @param buyer
     * @return
     */
    @Transactional(readOnly = true)
    public List<Order> getBuyerPendingOrders(User buyer) {
        return orderRepository.findByBuyerAndStatus(buyer, Order.OrderStatus.PENDING);
    }

    /**
     * READ — farmer's incoming orders (all statuses)
     *
     * @param farmer
     * @return
     */
    @Transactional(readOnly = true)
    public List<Order> getFarmerOrders(User farmer) {
        return orderRepository.findByProduceFarmer(farmer);
    }

    /**
     * READ — farmer's pending orders count (for badge)
     *
     * @param farmer
     * @return
     */
    @Transactional(readOnly = true)
    public long countFarmerPending(User farmer) {
        return orderRepository.countPendingByFarmer(farmer);
    }

    /**
     * Buyer: ALL orders regardless of status (for order history modal)
     *
     * @param buyer
     * @return
     */
    @Transactional(readOnly = true)
    public List<Order> getAllBuyerOrders(User buyer) {
        return orderRepository.findByBuyer(buyer);
    }
}
