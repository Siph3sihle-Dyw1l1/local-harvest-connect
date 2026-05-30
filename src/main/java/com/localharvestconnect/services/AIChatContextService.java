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
 * Builds a concise, token-safe DB context string for the AI system prompt. Hard
 * cap: 800 characters to stay within Groq's token limits.
 *
 * @author S DYWILI
 */
@Service
@Transactional(readOnly = true)
public class AIChatContextService {

    private static final int MAX_CONTEXT_CHARS = 800;
    private static final int LIST_LIMIT = 5;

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
     * Entry point — routes to the correct context builder based on role.Returns an empty string if user is null or role is unrecognised.Never
 throws — DB errors are caught so chat always works.
     * @param currentUser
     * @return 
     */
    public String buildContext(User currentUser) {
        if (currentUser == null || currentUser.getRole() == null) {
            return "";
        }
        try {
            String ctx = switch (currentUser.getRole()) {
                case ADMIN ->
                    buildAdminContext();
                case FARMER ->
                    buildFarmerContext(currentUser);
                case BUYER ->
                    buildBuyerContext(currentUser);
            };
            return truncate(ctx, MAX_CONTEXT_CHARS);
        } catch (Exception e) {
            System.err.println("AIChatContextService: DB context error: " + e.getMessage());
            return "Note: Live data temporarily unavailable.";
        }
    }

    // -------------------------------------------------------------------------
    // ADMIN CONTEXT
    // -------------------------------------------------------------------------
    private String buildAdminContext() {
        long pendingCount = userRepository.countPendingVerifications();
        long verifiedCount = userRepository.findVerifiedFarmers().size();
        long rejectedCount = userRepository.countRejectedFarmers();
        long totalBuyers = userRepository.countByRole(User.Role.BUYER);
        long totalOrders = orderRepository.countAllOrders();
        long activeListings = produceRepository.findAllActive().size();

        List<User> pending = userRepository.findUnverifiedFarmers();
        String pendingNames = pending.isEmpty() ? "none"
                : pending.stream()
                        .limit(LIST_LIMIT)
                        .map(u -> u.getFullName() + " (" + safeProvince(u) + ")")
                        .collect(Collectors.joining(", "));

        String recentOrders = orderRepository.findAllOrders().stream()
                .limit(LIST_LIMIT)
                .map(o -> o.getProduce().getCropName()
                + " — " + o.getStatus()
                + " (R" + o.getTotalPrice() + ")"
                + " by " + o.getBuyer().getFullName())
                .collect(Collectors.joining("; "));
        if (recentOrders.isBlank()) {
            recentOrders = "None.";
        }

        return """
            [LIVE DATA]
            Pending verifications: %d (%s)
            Verified farmers: %d | Rejected: %d
            Buyers: %d | Orders: %d | Active listings: %d
            Recent orders: %s
            [END DATA]
            """.formatted(pendingCount, pendingNames, verifiedCount,
                rejectedCount, totalBuyers, totalOrders,
                activeListings, recentOrders);
    }

    // -------------------------------------------------------------------------
    // FARMER CONTEXT
    // -------------------------------------------------------------------------
    private String buildFarmerContext(User farmer) {
        List<Produce> allListings = produceRepository.findByFarmer(farmer);
        List<Produce> activeListings = produceRepository.findActiveByFarmer(farmer);
        List<Order> allOrders = orderRepository.findByProduceFarmer(farmer);
        long pendingOrders = orderRepository.countPendingByFarmer(farmer);

        String listingSummary = activeListings.isEmpty() ? "None."
                : activeListings.stream()
                        .limit(LIST_LIMIT)
                        .map(p -> p.getCropName()
                        + " (" + safeCategory(p) + ", Grade " + safeGrade(p) + ")"
                        + " — " + p.getQuantityAvailable() + "kg"
                        + " @ R" + p.getPricePerKg() + "/kg")
                        .collect(Collectors.joining("; "));

        String orderSummary = allOrders.isEmpty() ? "None."
                : allOrders.stream()
                        .limit(LIST_LIMIT)
                        .map(o -> o.getProduce().getCropName()
                        + " x" + o.getQuantityRequested() + "kg"
                        + " — " + o.getStatus()
                        + " (buyer: " + o.getBuyer().getFullName() + ")")
                        .collect(Collectors.joining("; "));

        return """
            [LIVE DATA — %s]
            Listings: %d total (%d active, %d inactive)
            Active listings: %s
            Orders: %d total | %d pending response
            Recent orders: %s
            [END DATA]
            """.formatted(
                farmer.getFullName(),
                allListings.size(), activeListings.size(),
                allListings.size() - activeListings.size(),
                listingSummary,
                allOrders.size(), pendingOrders,
                orderSummary);
    }

    // -------------------------------------------------------------------------
    // BUYER CONTEXT
    // -------------------------------------------------------------------------
    private String buildBuyerContext(User buyer) {
        List<Order> allOrders = orderRepository.findByBuyer(buyer);
        List<Order> cartItems = orderRepository.findByBuyerAndStatus(buyer, Order.OrderStatus.PENDING);
        long marketplaceCount = produceRepository.findAllActive().size();

        String cartSummary = cartItems.isEmpty() ? "Empty."
                : cartItems.stream()
                        .limit(LIST_LIMIT)
                        .map(o -> o.getProduce().getCropName()
                        + " x" + o.getQuantityRequested() + "kg"
                        + " @ R" + o.getTotalPrice())
                        .collect(Collectors.joining("; "));

        String orderHistory = allOrders.isEmpty() ? "None."
                : allOrders.stream()
                        .limit(LIST_LIMIT)
                        .map(o -> o.getProduce().getCropName()
                        + " — " + o.getStatus()
                        + " (R" + o.getTotalPrice() + ")")
                        .collect(Collectors.joining("; "));

        return """
            [LIVE DATA — %s]
            Cart (%d items): %s
            Orders placed: %d | Recent: %s
            Marketplace listings available: %d
            [END DATA]
            """.formatted(
                buyer.getFullName(),
                cartItems.size(), cartSummary,
                allOrders.size(), orderHistory,
                marketplaceCount);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------
    private String truncate(String s, int maxChars) {
        if (s == null) {
            return "";
        }
        if (s.length() <= maxChars) {
            return s;
        }
        return s.substring(0, maxChars - 20) + "... [data truncated]";
    }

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
