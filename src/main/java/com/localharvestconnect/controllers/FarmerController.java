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

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/farmer")
public class FarmerController {

    private final ProduceService produceService;
    private final OrderService orderService;
    private final UserService userService;

    public FarmerController(ProduceService produceService,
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

    private void validateAddListingFields(String cropName, BigDecimal price, Integer quantity) {
        if (cropName == null || cropName.isBlank()) {
            throw new IllegalArgumentException("Crop Name is required.");
        }
        if (cropName.length() > 100) {
            throw new IllegalArgumentException("Crop Name must be 100 characters or less.");
        }
        if (price == null) {
            throw new IllegalArgumentException("Price is required.");
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than R0.00.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("Quantity is required.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
    }

    /**
     * GET /farmer/listings
     *
     * @param auth
     * @param model
     * @return
     */
    @GetMapping("/listings")
    public String listingsPage(Authentication auth, Model model) {
        User farmer = currentUser(auth);
        List<Produce> listings = Objects.requireNonNullElse(
                produceService.getByFarmer(farmer), Collections.<Produce>emptyList())
                .stream().filter(p -> p != null && p.isActive()).toList();
        long activeCount = listings.stream().filter(Objects::nonNull).filter(Produce::isActive).count();
        long pendingOrders = orderService.countPendingForFarmer(farmer);
        BigDecimal estRevenue = listings.stream()
                .filter(Objects::nonNull)
                .filter(Produce::isActive)
                .map(p -> Objects.requireNonNullElse(p.getPricePerKg(), BigDecimal.ZERO).multiply(
                BigDecimal.valueOf(p.getQuantityAvailable() != null ? p.getQuantityAvailable() : 0)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("farmer", farmer);
        model.addAttribute("listings", listings);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("estRevenue", estRevenue);
        model.addAttribute("totalViews", 0L);
        model.addAttribute("pageUser", auth != null ? auth.getName() : "Farmer");
        return "farmer_listings";
    }

    /**
     * POST /farmer/listings/add
     *
     * @param cropName
     * @param category
     * @param grade
     * @param weightKg
     * @param quantity
     * @param price
     * @param location
     * @param image
     * @param auth
     * @param redirect
     * @return
     */
    @PostMapping("/listings/add")
    public String addListing(
            @RequestParam(required = false) String cropName,
            @RequestParam(required = false, defaultValue = "Vegetables") String category,
            @RequestParam(required = false, defaultValue = "B") String grade,
            @RequestParam(required = false, defaultValue = "100") Integer weightKg,
            @RequestParam(value = "quantity", required = false) Integer quantity, // FIX: Mapped to HTML 'quantity'
            @RequestParam(required = false) BigDecimal price,
            @RequestParam(required = false) String location,
            @RequestParam(value = "image", required = false) MultipartFile image, // FIX: Mapped to HTML 'image'
            Authentication auth,
            RedirectAttributes redirect) {
        try {
            validateAddListingFields(cropName, price, quantity);
            User farmer = currentUser(auth);
            produceService.createListing(farmer, cropName.trim(), category, grade,
                    weightKg, quantity, price, image, location);
            redirect.addFlashAttribute("successMsg", "\"" + cropName.trim() + "\" listed successfully!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        } catch (IOException e) {
            redirect.addFlashAttribute("errorMsg", "Failed to upload listing image: " + e.getMessage());
        }
        return "redirect:/farmer/listings";
    }

    /**
     * POST /farmer/listings/edit
     *
     * @param id
     * @param cropName
     * @param category
     * @param grade
     * @param weightKg
     * @param quantity
     * @param price
     * @param location
     * @param image
     * @param redirect
     * @return
     */
    @PostMapping("/listings/edit")
    public String editListing(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String cropName,
            @RequestParam(required = false, defaultValue = "Vegetables") String category,
            @RequestParam(required = false, defaultValue = "B") String grade,
            @RequestParam(required = false, defaultValue = "100") Integer weightKg,
            @RequestParam(value = "quantity", required = false) Integer quantity, // FIX: Mapped to HTML 'quantity'
            @RequestParam(required = false) BigDecimal price,
            @RequestParam(required = false) String location,
            @RequestParam(value = "image", required = false) MultipartFile image,
            RedirectAttributes redirect) {
        if (id == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid listing ID.");
            return "redirect:/farmer/listings";
        }
        // ── Page-level validation ──────────────────────────────────────────────
        if (cropName == null || cropName.isBlank()) {
            redirect.addFlashAttribute("errorMsg", "Crop name is required.");
            return "redirect:/farmer/listings";
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            redirect.addFlashAttribute("errorMsg", "Price must be greater than R0.00.");
            return "redirect:/farmer/listings";
        }
        if (quantity == null || quantity < 0) {
            redirect.addFlashAttribute("errorMsg", "Quantity must be 0 or more.");
            return "redirect:/farmer/listings";
        }
        try {
            produceService.updateListing(id, cropName, category, grade, quantity, price, image, location);
            redirect.addFlashAttribute("successMsg", "\"" + cropName + "\" updated successfully.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", "Update failed: " + e.getMessage());
        } catch (IOException e) {
            redirect.addFlashAttribute("errorMsg", "Failed to upload replacement image: " + e.getMessage());
        }
        return "redirect:/farmer/listings";
    }

    /**
     * POST /farmer/listings/delete
     *
     * @param id
     * @param auth
     * @param redirect
     * @return
     */
    @PostMapping("/listings/delete")
    public String deleteListing(@RequestParam(required = false) Long id,
            Authentication auth,
            RedirectAttributes redirect) {
        if (id == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid listing ID.");
            return "redirect:/farmer/listings";
        }
        try {
            // Verify this listing belongs to the current farmer
            User farmer = currentUser(auth);
            Produce p = produceService.findById(id);
            if (p == null || p.getFarmer() == null || p.getFarmer().getId() == null
                    || !p.getFarmer().getId().equals(farmer.getId())) {
                redirect.addFlashAttribute("errorMsg", "You can only delete your own listings.");
                return "redirect:/farmer/listings";
            }
            produceService.deleteListing(id);
            redirect.addFlashAttribute("successMsg", "Listing removed successfully.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", "Delete failed: " + e.getMessage());
        }
        return "redirect:/farmer/listings";
    }

    /**
     * GET /farmer/orders
     *
     * @param auth
     * @param model
     * @return
     */
    @GetMapping("/orders")
    public String ordersPage(Authentication auth, Model model) {
        User farmer = currentUser(auth);
        model.addAttribute("farmer", farmer);
        model.addAttribute("orders", Objects.requireNonNullElse(
                orderService.getFarmerOrders(farmer), Collections.emptyList()));
        model.addAttribute("pendingCount", orderService.countPendingForFarmer(farmer));
        model.addAttribute("pageUser", auth != null ? auth.getName() : "Farmer");
        return "farmer_orders";
    }

    /**
     * POST /farmer/orders/approve
     *
     * @param orderId
     * @param redirect
     * @return
     */
    @PostMapping("/orders/approve")
    public String approveOrder(@RequestParam(required = false) Long orderId,
            RedirectAttributes redirect) {
        if (orderId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid order ID.");
            return "redirect:/farmer/orders";
        }
        try {
            orderService.approveOrder(orderId);
            redirect.addFlashAttribute("successMsg", "Order approved successfully.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", "Approval failed: " + e.getMessage());
        }
        return "redirect:/farmer/orders";
    }

    /**
     * POST /farmer/orders/reject
     *
     * @param orderId
     * @param redirect
     * @return
     */
    @PostMapping("/orders/reject")
    public String rejectOrder(@RequestParam(required = false) Long orderId,
            @RequestParam(required = false) String rejectionReason,
            RedirectAttributes redirect) {
        if (orderId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid order ID.");
            return "redirect:/farmer/orders";
        }
        try {
            orderService.rejectOrder(orderId, rejectionReason);
            redirect.addFlashAttribute("successMsg", "Order rejected.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", "Rejection failed: " + e.getMessage());
        }
        return "redirect:/farmer/orders";
    }

    /**
     * GET /farmer/analytics
     *
     * @param auth
     * @param model
     * @return
     */
    @GetMapping("/analytics")
    public String analyticsPage(Authentication auth, Model model) {
        User farmer = currentUser(auth);
        List<Produce> listings = Objects.requireNonNullElse(
                produceService.getByFarmer(farmer), Collections.<Produce>emptyList())
                .stream().filter(p -> p != null && p.isActive()).toList();
        long activeCount = listings.stream().filter(Objects::nonNull).filter(Produce::isActive).count();
        long pendingOrders = orderService.countPendingForFarmer(farmer);
        BigDecimal estRevenue = listings.stream()
                .filter(Objects::nonNull)
                .filter(Produce::isActive)
                .map(p -> Objects.requireNonNullElse(p.getPricePerKg(), BigDecimal.ZERO).multiply(
                BigDecimal.valueOf(p.getQuantityAvailable() != null ? p.getQuantityAvailable() : 0)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("farmer", farmer);
        model.addAttribute("listings", listings);
        model.addAttribute("orders", Objects.requireNonNullElse(
                orderService.getFarmerOrders(farmer), Collections.emptyList()));
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("estRevenue", estRevenue);
        model.addAttribute("pageUser", auth != null ? auth.getName() : "Farmer");
        return "farmer_analytics";
    }
}
