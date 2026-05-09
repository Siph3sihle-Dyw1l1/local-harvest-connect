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

    /** GET /farmer/listings */
    @GetMapping("/listings")
    public String listingsPage(Authentication auth, Model model) {
        User farmer = currentUser(auth);
        List<Produce> listings = produceService.getByFarmer(farmer);
        long activeCount   = listings.stream().filter(Produce::isActive).count();
        long pendingOrders = orderService.countPendingForFarmer(farmer);
        BigDecimal estRevenue = listings.stream()
            .filter(Produce::isActive)
            .map(p -> p.getPricePerKg().multiply(
                    BigDecimal.valueOf(p.getQuantityAvailable() != null ? p.getQuantityAvailable() : 0)))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("farmer",        farmer);
        model.addAttribute("listings",      listings);
        model.addAttribute("activeCount",   activeCount);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("estRevenue",    estRevenue);
        model.addAttribute("totalViews",    0L);
        return "farmer_listings";
    }

    /** POST /farmer/listings/add */
    @PostMapping("/listings/add")
    public String addListing(
            @RequestParam String cropName,
            @RequestParam(required = false, defaultValue = "Vegetables") String category,
            @RequestParam(required = false, defaultValue = "B") String grade,
            @RequestParam(required = false) Integer qty,
            @RequestParam BigDecimal price,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) MultipartFile photo,
            Authentication auth,
            RedirectAttributes redirect) {
        // ── Page-level validation (Assessment 4: empty, numeric, range) ──────
        if (cropName == null || cropName.isBlank()) {
            redirect.addFlashAttribute("errorMsg", "Crop name is required.");
            return "redirect:/farmer/listings";
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            redirect.addFlashAttribute("errorMsg", "Price must be greater than R0.00.");
            return "redirect:/farmer/listings";
        }
        if (qty != null && qty < 0) {
            redirect.addFlashAttribute("errorMsg", "Quantity cannot be negative.");
            return "redirect:/farmer/listings";
        }
        if (cropName.length() > 100) {
            redirect.addFlashAttribute("errorMsg", "Crop name must be 100 characters or less.");
            return "redirect:/farmer/listings";
        }
        try {
            User farmer = currentUser(auth);
            produceService.createListing(farmer, cropName, category, grade,
                    qty != null ? qty : 0, price, photo, location);
            redirect.addFlashAttribute("successMsg", "\"" + cropName + "\" listed successfully!");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Failed to add listing: " + e.getMessage());
        }
        return "redirect:/farmer/listings";
    }

    /** POST /farmer/listings/edit */
    @PostMapping("/listings/edit")
    public String editListing(
            @RequestParam Long id,
            @RequestParam String cropName,
            @RequestParam(required = false, defaultValue = "Vegetables") String category,
            @RequestParam Integer qty,
            @RequestParam BigDecimal price,
            RedirectAttributes redirect) {
        // ── Page-level validation ──────────────────────────────────────────────
        if (cropName == null || cropName.isBlank()) {
            redirect.addFlashAttribute("errorMsg", "Crop name is required.");
            return "redirect:/farmer/listings";
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            redirect.addFlashAttribute("errorMsg", "Price must be greater than R0.00.");
            return "redirect:/farmer/listings";
        }
        if (qty == null || qty < 0) {
            redirect.addFlashAttribute("errorMsg", "Quantity must be 0 or more.");
            return "redirect:/farmer/listings";
        }
        try {
            produceService.updateListing(id, cropName, category, qty, price);
            redirect.addFlashAttribute("successMsg", "\"" + cropName + "\" updated successfully.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Update failed: " + e.getMessage());
        }
        return "redirect:/farmer/listings";
    }

    /** POST /farmer/listings/delete */
    @PostMapping("/listings/delete")
    public String deleteListing(@RequestParam Long id,
                                Authentication auth,
                                RedirectAttributes redirect) {
        try {
            // Verify this listing belongs to the current farmer
            User farmer = currentUser(auth);
            Produce p = produceService.findById(id);
            if (!p.getFarmer().getId().equals(farmer.getId())) {
                redirect.addFlashAttribute("errorMsg", "You can only delete your own listings.");
                return "redirect:/farmer/listings";
            }
            produceService.deleteListing(id);
            redirect.addFlashAttribute("successMsg", "Listing removed successfully.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Delete failed: " + e.getMessage());
        }
        return "redirect:/farmer/listings";
    }

    /** GET /farmer/orders */
    @GetMapping("/orders")
    public String ordersPage(Authentication auth, Model model) {
        User farmer = currentUser(auth);
        model.addAttribute("farmer",       farmer);
        model.addAttribute("orders",       orderService.getFarmerOrders(farmer));
        model.addAttribute("pendingCount", orderService.countPendingForFarmer(farmer));
        return "farmer_orders";
    }

    /** POST /farmer/orders/approve */
    @PostMapping("/orders/approve")
    public String approveOrder(@RequestParam Long orderId,
                               RedirectAttributes redirect) {
        try {
            orderService.approveOrder(orderId);
            redirect.addFlashAttribute("successMsg", "Order approved successfully.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Approval failed: " + e.getMessage());
        }
        return "redirect:/farmer/orders";
    }

    /** POST /farmer/orders/reject */
    @PostMapping("/orders/reject")
    public String rejectOrder(@RequestParam Long orderId,
                              RedirectAttributes redirect) {
        try {
            orderService.rejectOrder(orderId);
            redirect.addFlashAttribute("successMsg", "Order rejected.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Rejection failed: " + e.getMessage());
        }
        return "redirect:/farmer/orders";
    }

    @PostMapping("/orders/prepare")
    public String prepareOrder(@RequestParam Long orderId,
                               RedirectAttributes redirect) {
        try {
            orderService.startPreparing(orderId);
            redirect.addFlashAttribute("successMsg", "Order moved to preparation.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Preparation update failed: " + e.getMessage());
        }
        return "redirect:/farmer/orders";
    }

    @PostMapping("/orders/ready")
    public String markOrderReady(@RequestParam Long orderId,
                                 RedirectAttributes redirect) {
        try {
            orderService.markReady(orderId);
            redirect.addFlashAttribute("successMsg", "Order marked ready for pickup or delivery.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Ready update failed: " + e.getMessage());
        }
        return "redirect:/farmer/orders";
    }

    /** GET /farmer/analytics */
    @GetMapping("/analytics")
    public String analyticsPage(Authentication auth, Model model) {
        User farmer = currentUser(auth);
        List<Produce> listings = produceService.getByFarmer(farmer);
        long activeCount   = listings.stream().filter(Produce::isActive).count();
        long pendingOrders = orderService.countPendingForFarmer(farmer);
        BigDecimal estRevenue = listings.stream()
            .filter(Produce::isActive)
            .map(p -> p.getPricePerKg().multiply(
                    BigDecimal.valueOf(p.getQuantityAvailable() != null ? p.getQuantityAvailable() : 0)))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("farmer",        farmer);
        model.addAttribute("listings",      listings);
        model.addAttribute("orders",        orderService.getFarmerOrders(farmer));
        model.addAttribute("activeCount",   activeCount);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("estRevenue",    estRevenue);
        return "farmer_analytics";
    }
}
