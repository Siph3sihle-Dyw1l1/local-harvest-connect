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

import java.math.BigDecimal;
import java.util.List;

@Controller
public class BuyerController {

    private final ProduceService produceService;
    private final OrderService   orderService;
    private final UserService    userService;

    public BuyerController(ProduceService produceService,
                           OrderService orderService,
                           UserService userService) {
        this.produceService = produceService;
        this.orderService   = orderService;
        this.userService    = userService;
    }

    private User currentUser(Authentication auth) {
        return userService.findByUsername(auth.getName());
    }

    /** GET /marketplace */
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
            minPrice = null; maxPrice = null;
        }

        var products = (search != null && !search.isBlank())
                ? produceService.search(search)
                : (category != null && !category.isBlank())
                    ? produceService.filterByCategory(category)
                    : (minPrice != null && maxPrice != null)
                        ? produceService.filterByPrice(minPrice, maxPrice)
                        : produceService.getAllActive();

        User buyer = currentUser(auth);
        int cartCount = orderService.getBuyerCart(buyer).size();

        model.addAttribute("products",   products);
        model.addAttribute("cartCount",  cartCount);
        model.addAttribute("search",     search);
        model.addAttribute("category",   category);
        model.addAttribute("minPrice",   minPrice);
        model.addAttribute("maxPrice",   maxPrice);
        return "marketplace";
    }

    /** GET /orders/cart */
    @GetMapping("/orders/cart")
    public String cartPage(Authentication auth, Model model) {
        User buyer = currentUser(auth);
        List<Order> cart = orderService.getBuyerCart(buyer);
        BigDecimal total = cart.stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("cartItems", cart);
        model.addAttribute("total",     total);
        return "order_request";
    }

    /** POST /orders/place */
    @PostMapping("/orders/place")
    public String placeOrder(
            @RequestParam Long produceId,
            @RequestParam(defaultValue = "1") Integer qty,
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
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Could not place order: " + e.getMessage());
        }
        return "redirect:/marketplace";
    }

    /** POST /orders/cancel */
    @PostMapping("/orders/cancel")
    public String cancelOrder(@RequestParam Long orderId,
                              RedirectAttributes redirect) {
        if (orderId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid order ID.");
            return "redirect:/orders/cart";
        }
        try {
            orderService.cancelOrder(orderId);
            redirect.addFlashAttribute("successMsg", "Item removed from cart.");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Could not remove item: " + e.getMessage());
        }
        return "redirect:/orders/cart";
    }

    /** GET /orders/history */
    @GetMapping("/orders/history")
    public String orderHistory(
            @RequestParam(required = false) String status,
            Authentication auth, Model model) {
        User buyer = currentUser(auth);
        var orders = orderService.getBuyerCart(buyer);
        model.addAttribute("orders",       orders);
        model.addAttribute("statusFilter", status);
        return "order_request";
    }
}
