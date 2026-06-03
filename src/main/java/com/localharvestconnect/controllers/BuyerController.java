package com.localharvestconnect.controllers;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.User;
import com.localharvestconnect.services.OrderService;
import com.localharvestconnect.services.ProduceService;
import com.localharvestconnect.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.ResponseBody;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.ResponseEntity;

@Controller
public class BuyerController {

    private final ProduceService produceService;
    private final OrderService orderService;
    private final UserService userService;

    public BuyerController(ProduceService produceService,
            OrderService orderService,
            UserService userService) {
        this.produceService = produceService;
        this.orderService = orderService;
        this.userService = userService;
    }

    private User currentUser(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            throw new IllegalStateException("Authenticated user is required.");
        }
        return Objects.requireNonNull(userService.findByUsername(auth.getName()),
                "Authenticated user was not found.");
    }

    /**
     * GET /marketplace
     *
     * @param search
     * @param category
     * @param minPrice
     * @param maxPrice
     * @param auth
     * @param model
     * @return
     */
    @GetMapping("/marketplace")
    public String marketplace(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            Authentication auth, Model model) {

        // ── Page-level validation on filter inputs ─────────────────────────
        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            model.addAttribute("filterError", "Minimum price cannot be negative.");
            minPrice = null;
        }
        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            model.addAttribute("filterError", "Maximum price cannot be negative.");
            maxPrice = null;
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            model.addAttribute("filterError", "Minimum price cannot exceed maximum price.");
            minPrice = null;
            maxPrice = null;
        }

        var products = Objects.requireNonNullElse((search != null && !search.isBlank())
                ? produceService.search(search)
                : (category != null && !category.isBlank())
                ? produceService.filterByCategory(category)
                : (minPrice != null && maxPrice != null)
                        ? produceService.filterByPrice(minPrice, maxPrice)
                        : produceService.getAllActive(), Collections.emptyList());

        User buyer = currentUser(auth);
        var cart = Objects.requireNonNullElse(orderService.getBuyerCart(buyer), Collections.emptyList());
        int cartCount = cart.size();

        model.addAttribute("products", products);
        model.addAttribute("produceList", products);
        model.addAttribute("cartCount", cartCount);
        model.addAttribute("search", search);
        model.addAttribute("category", category);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("pageUser", auth != null ? auth.getName() : "Buyer");
        return "marketplace";
    }

    /**
     * GET /orders/cart
     *
     * @param auth
     * @param model
     * @return
     */
    @GetMapping("/orders/cart")
    public String cartPage(Authentication auth, Model model) {
        User buyer = currentUser(auth);
        List<Order> cart = Objects.requireNonNullElse(
                orderService.getBuyerCart(buyer), Collections.emptyList());
        BigDecimal total = cart.stream()
                .filter(Objects::nonNull)
                .map(o -> Objects.requireNonNullElse(o.getTotalPrice(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("cartItems", cart);
        model.addAttribute("total", total);
        return "order_request";
    }

    /**
     * POST /orders/place
     *
     * @param produceId
     * @param qty
     * @param auth
     * @param redirect
     * @return
     */
    @PostMapping("/orders/place")
    public String placeOrder(
            @RequestParam(required = false) Long produceId,
            @RequestParam(required = false, defaultValue = "1") Integer qty,
            Authentication auth,
            RedirectAttributes redirect) {
        // ── Page-level validation ──────────────────────────────────────────
        if (produceId == null) {
            redirect.addFlashAttribute("errorMsg", "No product selected. Please choose a product first.");
            return "redirect:/marketplace";
        }
        if (qty == null || qty <= 0) {
            redirect.addFlashAttribute("errorMsg", "Quantity must be at least 1 kg.");
            return "redirect:/marketplace";
        }
        if (qty > 10000) {
            redirect.addFlashAttribute("errorMsg", "Quantity cannot exceed 10,000 kg per order. Contact us for bulk arrangements.");
            return "redirect:/marketplace";
        }
        try {
            User buyer = currentUser(auth);
            orderService.placeOrder(buyer, produceId, qty);
            redirect.addFlashAttribute("successMsg", "Item added to your cart successfully!");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("errorMsg", "Could not place order: " + e.getMessage());
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/marketplace";
    }

    /**
     * POST /orders/cancel
     *
     * @param orderId
     * @param redirect
     * @return
     */
    @PostMapping("/orders/cancel")
    public String cancelOrder(@RequestParam(required = false) Long orderId,
            RedirectAttributes redirect) {
        if (orderId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid order ID.");
            return "redirect:/orders/cart";
        }
        try {
            orderService.cancelOrder(orderId);
            redirect.addFlashAttribute("successMsg", "Item removed from cart.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("errorMsg", "Could not remove item: " + e.getMessage());
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/orders/cart";
    }

    /**
     * GET /orders/history
     *
     * @param status
     * @param auth
     * @param model
     * @return
     */
    @GetMapping("/orders/history")
    public String orderHistory(
            @RequestParam(required = false) String status,
            Authentication auth, Model model) {
        User buyer = currentUser(auth);
        var orders = Objects.requireNonNullElse(
                orderService.getBuyerCart(buyer), Collections.emptyList());
        model.addAttribute("orders", orders);
        model.addAttribute("statusFilter", status);
        return "order_request";
    }

    /**
     * GET /api/buyer/cart — returns buyer's cart as JSON for the marketplace
     * modal
     *
     * @param auth
     * @return
     */
    /**
     * GET /api/buyer/cart Returns the buyer's pending cart items as JSON for
     * the marketplace modal.
     *
     * @param auth
     * @return
     */
    @GetMapping("/api/buyer/cart")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getCartJson(Authentication auth) {
        User buyer = currentUser(auth);
        List<Order> cart = Objects.requireNonNullElse(
                orderService.getBuyerCart(buyer), Collections.emptyList());

        List<Map<String, Object>> result = cart.stream().map(o -> {
            Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("id", o.getId());
            item.put("cropName", o.getProduce() != null ? o.getProduce().getCropName() : "");
            item.put("photoUrl", o.getProduce() != null ? o.getProduce().getPhotoUrl() : null);
            item.put("pricePerKg", o.getProduce() != null ? o.getProduce().getPricePerKg() : 0);
            item.put("quantity", o.getQuantityRequested());
            item.put("totalPrice", o.getTotalPrice());
            item.put("status", o.getStatus() != null ? o.getStatus().name().toLowerCase() : "pending");
            item.put("farmerName", o.getProduce() != null && o.getProduce().getFarmer() != null
                    ? o.getProduce().getFarmer().getFullName() : "");
            return item;
        }).collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/buyer/orders Returns the buyer's full order history as JSON for
     * the order tracking modal.
     *
     * @param auth
     * @return
     */
    @GetMapping("/api/buyer/orders")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getOrdersJson(Authentication auth) {
        User buyer = currentUser(auth);
        // findByBuyer returns ALL statuses — pending, approved, rejected, delivered
        List<Order> orders = Objects.requireNonNullElse(
                orderService.getAllBuyerOrders(buyer), Collections.emptyList());

        List<Map<String, Object>> result = orders.stream().map(o -> {
            Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("id", o.getId());
            item.put("cropName", o.getProduce() != null ? o.getProduce().getCropName() : "");
            item.put("photoUrl", o.getProduce() != null ? o.getProduce().getPhotoUrl() : null);
            item.put("pricePerKg", o.getProduce() != null ? o.getProduce().getPricePerKg() : 0);
            item.put("quantity", o.getQuantityRequested());
            item.put("totalPrice", o.getTotalPrice());
            item.put("status", o.getStatus() != null ? o.getStatus().name().toLowerCase() : "pending");
            item.put("farmerName", o.getProduce() != null && o.getProduce().getFarmer() != null
                    ? o.getProduce().getFarmer().getFullName() : "");
            item.put("orderDate", o.getOrderDate() != null ? o.getOrderDate().toString() : "");

            // ADD THIS LINE HERE:
            item.put("rejectionReason", o.getRejectionReason());

            return item;
        }).collect(java.util.stream.Collectors.toList());
        
        return ResponseEntity.ok(result);
    }
}
