package com.localharvestconnect.controllers;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.services.OrderService;
import com.localharvestconnect.services.ProduceService;
import com.localharvestconnect.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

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
        return userService.findByUsername(auth.getName());
    }

    private void addBuyerContext(Model model, User buyer) {
        model.addAttribute("buyer", buyer);
        model.addAttribute("cartCount", orderService.getBuyerCart(buyer).size());
    }

    /** GET /marketplace */
    @GetMapping("/marketplace")
    public String marketplace(@RequestParam(required = false) String search,
                              @RequestParam(required = false) String category,
                              @RequestParam(required = false) BigDecimal minPrice,
                              @RequestParam(required = false) BigDecimal maxPrice,
                              Authentication auth,
                              Model model) {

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

        var products = (search != null && !search.isBlank())
                ? produceService.search(search)
                : (category != null && !category.isBlank())
                ? produceService.filterByCategory(category)
                : (minPrice != null && maxPrice != null)
                ? produceService.filterByPrice(minPrice, maxPrice)
                : produceService.getAllActive();

        User buyer = currentUser(auth);
        addBuyerContext(model, buyer);
        model.addAttribute("products", products);
        model.addAttribute("search", search);
        model.addAttribute("category", category);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "marketplace";
    }

    /** GET /orders/checkout */
    @GetMapping("/orders/checkout")
    public String checkoutPage(@RequestParam Long produceId,
                               @RequestParam(defaultValue = "1") Integer qty,
                               Authentication auth,
                               RedirectAttributes redirect,
                               Model model) {
        if (produceId == null) {
            redirect.addFlashAttribute("errorMsg", "Please choose a product before checkout.");
            return "redirect:/marketplace";
        }
        if (qty == null || qty <= 0) {
            redirect.addFlashAttribute("errorMsg", "Quantity must be at least 1 kg.");
            return "redirect:/marketplace";
        }

        try {
            User buyer = currentUser(auth);
            Produce produce = produceService.findById(produceId);
            if (!produce.isActive()) {
                redirect.addFlashAttribute("errorMsg", "This product is no longer available.");
                return "redirect:/marketplace";
            }
            if (produce.getQuantityAvailable() == null || produce.getQuantityAvailable() < qty) {
                redirect.addFlashAttribute("errorMsg", "Requested quantity is no longer available.");
                return "redirect:/marketplace";
            }

            addBuyerContext(model, buyer);
            model.addAttribute("product", produce);
            model.addAttribute("qty", qty);
            model.addAttribute("requestedDate", LocalDate.now().plusDays(1));
            model.addAttribute("minRequestedDate", LocalDate.now());
            model.addAttribute("estimatedTotal",
                    produce.getPricePerKg().multiply(BigDecimal.valueOf(qty)));
            return "order_checkout";
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Could not open checkout: " + e.getMessage());
            return "redirect:/marketplace";
        }
    }

    /** GET /orders/cart */
    @GetMapping("/orders/cart")
    public String cartPage(Authentication auth, Model model) {
        User buyer = currentUser(auth);
        List<Order> cart = orderService.getBuyerCart(buyer);
        BigDecimal total = cart.stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        addBuyerContext(model, buyer);
        model.addAttribute("cartItems", cart);
        model.addAttribute("total", total);
        return "order_request";
    }

    /** POST /orders/place */
    @PostMapping("/orders/place")
    public String placeOrder(@RequestParam Long produceId,
                             @RequestParam(defaultValue = "1") Integer qty,
                             @RequestParam Order.FulfillmentMethod fulfillmentMethod,
                             @RequestParam String contactPhone,
                             @RequestParam(required = false) String deliveryAddress,
                             @RequestParam(required = false) String buyerNotes,
                             @RequestParam(required = false) LocalDate requestedDate,
                             Authentication auth,
                             RedirectAttributes redirect) {
        if (produceId == null) {
            redirect.addFlashAttribute("errorMsg", "No product selected. Please choose a product first.");
            return "redirect:/marketplace";
        }
        if (qty == null || qty <= 0) {
            redirect.addFlashAttribute("errorMsg", "Quantity must be at least 1 kg.");
            return "redirect:/orders/checkout?produceId=" + produceId + "&qty=" + Math.max(1, qty == null ? 1 : qty);
        }
        if (qty > 10000) {
            redirect.addFlashAttribute("errorMsg", "Quantity cannot exceed 10,000 kg per order. Contact us for bulk arrangements.");
            return "redirect:/orders/checkout?produceId=" + produceId + "&qty=" + qty;
        }
        if (contactPhone == null || contactPhone.isBlank()) {
            redirect.addFlashAttribute("errorMsg", "Contact phone is required.");
            return "redirect:/orders/checkout?produceId=" + produceId + "&qty=" + qty;
        }
        if (fulfillmentMethod == Order.FulfillmentMethod.DELIVERY
                && (deliveryAddress == null || deliveryAddress.isBlank())) {
            redirect.addFlashAttribute("errorMsg", "Delivery address is required for delivery orders.");
            return "redirect:/orders/checkout?produceId=" + produceId + "&qty=" + qty;
        }
        if (requestedDate != null && requestedDate.isBefore(LocalDate.now())) {
            redirect.addFlashAttribute("errorMsg", "Requested date cannot be in the past.");
            return "redirect:/orders/checkout?produceId=" + produceId + "&qty=" + qty;
        }

        try {
            User buyer = currentUser(auth);
            orderService.placeOrder(
                    buyer, produceId, qty, fulfillmentMethod, contactPhone,
                    deliveryAddress, buyerNotes, requestedDate
            );
            redirect.addFlashAttribute("successMsg", "Order submitted successfully. The farmer can now review it.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/orders/checkout?produceId=" + produceId + "&qty=" + qty;
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Could not place order: " + e.getMessage());
            return "redirect:/orders/checkout?produceId=" + produceId + "&qty=" + qty;
        }
        return "redirect:/orders/cart";
    }

    /** POST /orders/cancel */
    @PostMapping("/orders/cancel")
    public String cancelOrder(@RequestParam Long orderId,
                              Authentication auth,
                              RedirectAttributes redirect) {
        if (orderId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid order ID.");
            return "redirect:/orders/cart";
        }
        try {
            User buyer = currentUser(auth);
            orderService.cancelOrder(orderId, buyer);
            redirect.addFlashAttribute("successMsg", "Order cancelled and recorded in your history.");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Could not remove item: " + e.getMessage());
        }
        return "redirect:/orders/cart";
    }

    @PostMapping("/orders/confirm-receipt")
    public String confirmReceipt(@RequestParam Long orderId,
                                 Authentication auth,
                                 RedirectAttributes redirect) {
        if (orderId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid order ID.");
            return "redirect:/orders/history";
        }
        try {
            User buyer = currentUser(auth);
            orderService.confirmFulfilled(orderId, buyer);
            redirect.addFlashAttribute("successMsg", "Order marked as fulfilled. Thank you for confirming receipt.");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Could not confirm receipt: " + e.getMessage());
        }
        return "redirect:/orders/history";
    }

    /** GET /orders/history */
    @GetMapping("/orders/history")
    public String orderHistory(@RequestParam(required = false) String status,
                               Authentication auth,
                               Model model) {
        User buyer = currentUser(auth);
        var orders = orderService.getBuyerOrders(buyer).stream()
                .filter(order -> status == null || status.isBlank()
                        || order.getStatus().name().equalsIgnoreCase(status))
                .toList();
        addBuyerContext(model, buyer);
        model.addAttribute("orders", orders);
        model.addAttribute("statusFilter", status);
        return "order_history";
    }
}
