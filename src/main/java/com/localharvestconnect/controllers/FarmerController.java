package com.localharvestconnect.controllers;

import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.services.OrderService;
import com.localharvestconnect.services.ProduceService;
import com.localharvestconnect.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

/**
 * FarmerController — handles all farmer-side pages.
 *
 * URL mapping:
 *   GET  /farmer/listings         → farmer_listings.jsp  (My Listings tab)
 *   GET  /farmer/orders           → farmer_orders.jsp    (Incoming Orders tab)
 *   GET  /farmer/analytics        → farmer_analytics.jsp (Analytics tab)
 *   POST /farmer/listings/add     → add new listing
 *   POST /farmer/listings/edit    → update listing
 *   POST /farmer/listings/delete  → delete listing
 *   POST /farmer/orders/approve   → approve incoming order
 *   POST /farmer/orders/reject    → reject incoming order
 */
@Controller
@RequestMapping("/farmer")
public class FarmerController {

    private final ProduceService produceService;
    private final OrderService   orderService;
    private final UserService    userService;

    public FarmerController(ProduceService produceService,
                            OrderService orderService,
                            UserService userService) {
        this.produceService = produceService;
        this.orderService   = orderService;
        this.userService    = userService;
    }

    private User currentUser(Authentication auth) {
        return userService.findByUsername(auth.getName());
    }

    /** GET /farmer/listings — My Listings tab */
    @GetMapping("/listings")
    public String listingsPage(Authentication auth, Model model) {
        User farmer = currentUser(auth);
        List<Produce> listings = produceService.getByFarmer(farmer);

        model.addAttribute("farmer",   farmer);
        model.addAttribute("listings", listings);
        model.addAttribute("activeCount",  listings.stream().filter(Produce::isActive).count());
        model.addAttribute("totalViews",   0L);   // extend Produce entity with views if needed
        model.addAttribute("pendingOrders", orderService.countPendingForFarmer(farmer));
        model.addAttribute("estRevenue",
            listings.stream()
                    .filter(Produce::isActive)
                    .map(p -> p.getPricePerKg().multiply(BigDecimal.valueOf(p.getQuantityAvailable())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add));

        return "farmer_listings";  // → WEB-INF/views/farmer_listings.jsp
    }

    /** POST /farmer/listings/add — INSERT new listing */
    @PostMapping("/listings/add")
    public String addListing(
            @RequestParam String cropName,
            @RequestParam String category,
            @RequestParam(required = false, defaultValue = "B") String grade,
            @RequestParam(defaultValue = "100") Integer qty,
            @RequestParam BigDecimal price,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) MultipartFile photo,
            Authentication auth,
            RedirectAttributes redirect) {
        try {
            User farmer = currentUser(auth);
            produceService.createListing(farmer, cropName, category, grade, qty, price, photo, location);
            redirect.addFlashAttribute("successMsg", cropName + " listed successfully!");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Failed to add listing: " + e.getMessage());
        }
        return "redirect:/farmer/listings";
    }

    /** POST /farmer/listings/edit — UPDATE listing */
    @PostMapping("/listings/edit")
    public String editListing(
            @RequestParam Long id,
            @RequestParam String cropName,
            @RequestParam String category,
            @RequestParam Integer qty,
            @RequestParam BigDecimal price,
            RedirectAttributes redirect) {
        try {
            produceService.updateListing(id, cropName, category, qty, price);
            redirect.addFlashAttribute("successMsg", "Listing updated.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Update failed: " + e.getMessage());
        }
        return "redirect:/farmer/listings";
    }

    /** POST /farmer/listings/delete — soft DELETE listing */
    @PostMapping("/listings/delete")
    public String deleteListing(@RequestParam Long id, RedirectAttributes redirect) {
        try {
            produceService.deleteListing(id);
            redirect.addFlashAttribute("successMsg", "Listing removed.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Delete failed: " + e.getMessage());
        }
        return "redirect:/farmer/listings";
    }

    /** GET /farmer/orders — Incoming Orders tab */
    @GetMapping("/orders")
    public String ordersPage(Authentication auth, Model model) {
        User farmer = currentUser(auth);
        model.addAttribute("farmer", farmer);
        model.addAttribute("orders", orderService.getFarmerOrders(farmer));
        model.addAttribute("pendingCount", orderService.countPendingForFarmer(farmer));
        return "farmer_orders";  // → WEB-INF/views/farmer_orders.jsp
    }

    /** POST /farmer/orders/approve — UPDATE order status = APPROVED */
    @PostMapping("/orders/approve")
    public String approveOrder(@RequestParam Long orderId, RedirectAttributes redirect) {
        try {
            orderService.approveOrder(orderId);
            redirect.addFlashAttribute("successMsg", "Order approved.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Approval failed: " + e.getMessage());
        }
        return "redirect:/farmer/orders";
    }

    /** POST /farmer/orders/reject — UPDATE order status = REJECTED */
    @PostMapping("/orders/reject")
    public String rejectOrder(@RequestParam Long orderId, RedirectAttributes redirect) {
        try {
            orderService.rejectOrder(orderId);
            redirect.addFlashAttribute("successMsg", "Order rejected.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Rejection failed: " + e.getMessage());
        }
        return "redirect:/farmer/orders";
    }

    /** GET /farmer/analytics — Analytics tab */
    @GetMapping("/analytics")
    public String analyticsPage(Authentication auth, Model model) {
        User farmer = currentUser(auth);
        List<Produce> listings = produceService.getByFarmer(farmer);
        model.addAttribute("farmer",   farmer);
        model.addAttribute("listings", listings);
        model.addAttribute("orders",   orderService.getFarmerOrders(farmer));
        return "farmer_analytics";  // → WEB-INF/views/farmer_analytics.jsp
    }
}
