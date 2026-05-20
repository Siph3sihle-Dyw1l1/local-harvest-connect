package com.localharvestconnect.services;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.OrderRepository;
import com.localharvestconnect.repositories.ProduceRepository;
import com.localharvestconnect.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author S DYWILI
 */
@Service
@Transactional(readOnly = true)
public class AIChatContextService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ProduceRepository produceRepository;

    public AIChatContextService(UserRepository userRepository,
            OrderRepository orderRepository,
            ProduceRepository produceRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.produceRepository = produceRepository;
    }

    /**
     * Entry point — routes to the correct context builder based on role.Returns
     * empty string if user is null or role is unrecognised.Never throws — DB
     * errors are caught so chat always works.
     *
     * @param currentUser
     * @return
     */
    public String buildContext(User currentUser) {
        if (currentUser == null || currentUser.getRole() == null) {
            return "";
        }
        try {
            return switch (currentUser.getRole()) {
                case ADMIN ->
                    buildAdminContext();
                case FARMER ->
                    buildFarmerContext(currentUser);
                case BUYER ->
                    buildBuyerContext(currentUser);
            };
        } catch (Exception e) {
            System.err.println("AIChatContextService: DB context error: " + e.getMessage());
            return "Note: Live data temporarily unavailable. Do not guess or invent any numbers.";
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ADMIN CONTEXT — platform-wide stats visible on the admin dashboard
    // ─────────────────────────────────────────────────────────────────────────
    private String buildAdminContext() {
        long pendingCount = userRepository.countPendingVerifications();
        long verifiedCount = userRepository.findVerifiedFarmers().size();
        long rejectedCount = userRepository.countRejectedFarmers();
        long totalBuyers = userRepository.countByRole(User.Role.BUYER);
        long totalOrders = orderRepository.countAllOrders();
        long activeListings = produceRepository.findAllActive().size();

        // Names + provinces of pending farmers so admin can answer "who is pending"
        List<User> pending = userRepository.findUnverifiedFarmers();
        String pendingNames = pending.isEmpty()
                ? "none"
                : pending.stream()
                        .map(u -> u.getFullName() + " (" + safeProvince(u) + ")")
                        .collect(Collectors.joining(", "));

        // Last 5 orders for quick overview
        String recentOrders = orderRepository.findAllOrders().stream()
                .limit(5)
                .map(o -> o.getProduce().getCropName()
                + " — " + o.getStatus()
                + " (R" + o.getTotalPrice() + ")"
                + " by " + o.getBuyer().getFullName())
                .collect(Collectors.joining("; "));
        if (recentOrders.isBlank()) {
            recentOrders = "No orders yet.";
        }

        return """
            === LIVE ADMIN DASHBOARD DATA ===
            Farmers pending verification : %d
            Pending farmer names         : %s
            Verified active farmers      : %d
            Rejected/deactivated farmers : %d
            Total registered buyers      : %d
            Total orders in system       : %d
            Active produce listings      : %d
            Recent orders (last 5)       : %s
            === END LIVE DATA ===
            IMPORTANT: Answer using ONLY the numbers above. Never invent or estimate statistics.
            """.formatted(pendingCount, pendingNames, verifiedCount,
                rejectedCount, totalBuyers, totalOrders,
                activeListings, recentOrders);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FARMER CONTEXT — this farmer's own listings and incoming orders
    // ─────────────────────────────────────────────────────────────────────────
    private String buildFarmerContext(User farmer) {
        List<Produce> allListings = produceRepository.findByFarmer(farmer);
        List<Produce> activeListings = produceRepository.findActiveByFarmer(farmer);
        List<Order> allOrders = orderRepository.findByProduceFarmer(farmer);
        long pendingOrders = orderRepository.countPendingByFarmer(farmer);

        String listingSummary = activeListings.isEmpty()
                ? "No active listings."
                : activeListings.stream()
                        .map(p -> p.getCropName()
                        + " (" + safeCategory(p) + ", Grade " + safeGrade(p) + ")"
                        + " — " + p.getQuantityAvailable() + "kg"
                        + " @ R" + p.getPricePerKg() + "/kg")
                        .collect(Collectors.joining("; "));

        String orderSummary = allOrders.isEmpty()
                ? "No orders received yet."
                : allOrders.stream().limit(5)
                        .map(o -> o.getProduce().getCropName()
                        + " x" + o.getQuantityRequested() + "kg"
                        + " — " + o.getStatus()
                        + " (buyer: " + o.getBuyer().getFullName() + ")")
                        .collect(Collectors.joining("; "));

        return """
            === LIVE FARMER DASHBOARD DATA FOR %s ===
            Total listings               : %d (Active: %d | Inactive: %d)
            Active listings detail       : %s
            Total orders received        : %d
            Orders pending your response : %d
            Recent orders (last 5)       : %s
            === END LIVE DATA ===
            IMPORTANT: Answer using ONLY the data above. Never invent or estimate statistics.
            """.formatted(
                farmer.getFullName(),
                allListings.size(), activeListings.size(),
                allListings.size() - activeListings.size(),
                listingSummary,
                allOrders.size(), pendingOrders,
                orderSummary);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // BUYER CONTEXT — this buyer's cart and order history
    // ─────────────────────────────────────────────────────────────────────────
    private String buildBuyerContext(User buyer) {
        List<Order> allOrders = orderRepository.findByBuyer(buyer);
        List<Order> cartItems = orderRepository.findByBuyerAndStatus(buyer, Order.OrderStatus.PENDING);
        long marketplaceCount = produceRepository.findAllActive().size();

        String cartSummary = cartItems.isEmpty()
                ? "Cart is empty."
                : cartItems.stream()
                        .map(o -> o.getProduce().getCropName()
                        + " x" + o.getQuantityRequested() + "kg"
                        + " @ R" + o.getTotalPrice())
                        .collect(Collectors.joining("; "));

        String orderHistory = allOrders.isEmpty()
                ? "No orders placed yet."
                : allOrders.stream().limit(5)
                        .map(o -> o.getProduce().getCropName()
                        + " — " + o.getStatus()
                        + " (R" + o.getTotalPrice() + ")")
                        .collect(Collectors.joining("; "));

        return """
            === LIVE BUYER DATA FOR %s ===
            Items in cart (pending)      : %d
            Cart contents                : %s
            Total orders placed (all)    : %d
            Recent order history (last 5): %s
            Listings available on market : %d
            === END LIVE DATA ===
            IMPORTANT: Answer using ONLY the data above. Never invent or estimate statistics.
            """.formatted(
                buyer.getFullName(),
                cartItems.size(), cartSummary,
                allOrders.size(), orderHistory,
                marketplaceCount);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // NULL-SAFE HELPERS
    // ─────────────────────────────────────────────────────────────────────────
    private String safeProvince(User u) {
        return u.getProvince() != null ? u.getProvince() : "province unknown";
    }

    private String safeCategory(Produce p) {
        return p.getCategory() != null ? p.getCategory() : "uncategorised";
    }

    private String safeGrade(Produce p) {
        return p.getGrade() != null ? p.getGrade() : "N/A";
    }
}
