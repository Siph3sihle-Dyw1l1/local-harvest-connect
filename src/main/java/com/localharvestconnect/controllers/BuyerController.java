package com.localharvestconnect.controllers;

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

/**
 * BuyerController — handles marketplace browsing and order placement.
 *
 * URL mapping:
 *   GET  /marketplace         → marketplace.jsp
 *   GET  /orders/cart         → order_request.jsp (cart view)
 *   POST /orders/place        → place an order (INSERT)
 *   POST /orders/cancel       → cancel/remove from cart (DELETE)
 *   GET  /orders/history      → order history view
 */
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

    /** GET /marketplace — browse all active produce listings */
    @GetMapping("/marketplace")
    public String marketplace(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            Authentication auth, Model model) {

        var products = (search != null && !search.isBlank())
                ? produceService.search(search)
                : (category != null && !category.isBlank())
                    ? produceService.filterByCategory(category)
                    : (minPrice != null && maxPrice != null)
                        ? produceService.filterByPrice(minPrice, maxPrice)
                        : produceService.getAllActive();

        User buyer = currentUser(auth);
        model.addAttribute("products",   products);
        model.addAttribute("cartCount",  orderService.getBuyerCart(buyer).size());
        model.addAttribute("search",     search);
        model.addAttribute("category",   category);
        return "marketplace";  // → WEB-INF/views/marketplace.jsp
    }

    /** GET /orders/cart — show buyer's current cart */
    @GetMapping("/orders/cart")
    public String cartPage(Authentication auth, Model model) {
        User buyer = currentUser(auth);
        var cart = orderService.getBuyerCart(buyer);
        BigDecimal total = cart.stream()
                .map(o -> o.getTotalPrice())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("cartItems", cart);
        model.addAttribute("total",     total);
        return "order_request";  // → WEB-INF/views/order_request.jsp
    }

    /** POST /orders/place — INSERT order + decrement stock */
    @PostMapping("/orders/place")
    public String placeOrder(
            @RequestParam Long produceId,
            @RequestParam(defaultValue = "1") Integer qty,
            Authentication auth,
            RedirectAttributes redirect) {
        try {
            User buyer = currentUser(auth);
            orderService.placeOrder(buyer, produceId, qty);
            redirect.addFlashAttribute("successMsg", "Item added to your cart!");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/marketplace";
    }

    /** POST /orders/cancel — DELETE pending order + restore stock */
    @PostMapping("/orders/cancel")
    public String cancelOrder(@RequestParam Long orderId,
                              Authentication auth,
                              RedirectAttributes redirect) {
        try {
            orderService.cancelOrder(orderId);
            redirect.addFlashAttribute("successMsg", "Item removed from cart.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/orders/cart";
    }

    /** GET /orders/history — buyer's full order history */
    @GetMapping("/orders/history")
    public String orderHistory(Authentication auth, Model model) {
        User buyer = currentUser(auth);
        model.addAttribute("orders", orderService.getBuyerCart(buyer));
        return "order_history";  // → WEB-INF/views/order_history.jsp
    }
}
