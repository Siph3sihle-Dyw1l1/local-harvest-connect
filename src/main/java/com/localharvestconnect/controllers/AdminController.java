package com.localharvestconnect.controllers;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.services.ReportService;
import com.localharvestconnect.services.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final ReportService reportService;

    public AdminController(UserService userService, ReportService reportService) {
        this.userService = userService;
        this.reportService = reportService;
    }

    /**
     * GET /admin
     *
     * @param auth
     * @param model
     * @return
     */
    @GetMapping({"", "/"})
    public String adminHome(Authentication auth, Model model) {
        List<User> pendingFarmers = Objects.requireNonNullElse(
                reportService.getPendingFarmers(), Collections.emptyList());
        List<User> verifiedFarmers = Objects.requireNonNullElse(
                reportService.getVerifiedFarmers(), Collections.emptyList());

        model.addAttribute("pageUser", auth != null ? auth.getName() : "Admin");
        model.addAttribute("pendingFarmers", pendingFarmers);
        model.addAttribute("verifiedFarmers", verifiedFarmers);
        model.addAttribute("pendingCount", userService.countPending());
        model.addAttribute("activeFarmers", verifiedFarmers.size());
        model.addAttribute("totalOrders", reportService.countOrders());
        model.addAttribute("rejectedCount", reportService.countRejected());
        return "admin";
    }

    /**
     * POST /admin/approve
     *
     * @param farmerId
     * @param redirect
     * @return
     */
    @PostMapping("/approve")
    public String approveFarmer(@RequestParam(required = false) Long farmerId,
            RedirectAttributes redirect) {
        if (farmerId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid farmer ID.");
            return "redirect:/admin";
        }
        try {
            userService.approveFarmer(farmerId);
            redirect.addFlashAttribute("successMsg", "Farmer approved and granted Marketplace access.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", "Approval failed: " + e.getMessage());
        }
        return "redirect:/admin";
    }

    /**
     * POST /admin/reject
     *
     * @param farmerId
     * @param redirect
     * @return
     */
    @PostMapping("/reject")
    public String rejectFarmer(@RequestParam(required = false) Long farmerId,
            RedirectAttributes redirect) {
        if (farmerId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid farmer ID.");
            return "redirect:/admin";
        }
        try {
            userService.deactivateUser(farmerId);
            redirect.addFlashAttribute("successMsg", "Farmer rejected and account deactivated.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", "Rejection failed: " + e.getMessage());
        }
        return "redirect:/admin";
    }

    /**
     * POST /admin/edit
     *
     * @param farmerId
     * @param redirect
     * @param fullName
     * @param status
     * @param email
     * @param gpsLocation
     * @param phone
     * @param province
     * @return
     */
    @PostMapping("/edit")
    public String editFarmer(
            @RequestParam(required = false) Long farmerId,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String gpsLocation,
            @RequestParam(required = false) String status,
            RedirectAttributes redirect) {
        if (farmerId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid farmer ID.");
            return "redirect:/admin";
        }
        // ── Page-level validation ──────────────────────────────────────────
        if (fullName == null || fullName.isBlank()) {
            redirect.addFlashAttribute("errorMsg", "Full name is required.");
            return "redirect:/admin";
        }
        if (fullName.length() > 100) {
            redirect.addFlashAttribute("errorMsg", "Full name must be 100 characters or less.");
            return "redirect:/admin";
        }
        if (email != null && !email.isBlank() && !email.contains("@")) {
            redirect.addFlashAttribute("errorMsg", "Please enter a valid email address.");
            return "redirect:/admin";
        }
        if (phone != null && !phone.isBlank() && phone.length() < 10) {
            redirect.addFlashAttribute("errorMsg", "Phone number must be at least 10 digits.");
            return "redirect:/admin";
        }
        try {
            userService.updateFarmer(farmerId, fullName, email, phone, province, gpsLocation);
            if ("approved".equalsIgnoreCase(status)) {
                userService.approveFarmer(farmerId);
            } else if ("rejected".equalsIgnoreCase(status)) {
                userService.deactivateUser(farmerId);
            } else if ("pending".equalsIgnoreCase(status)) {
                userService.reactivateUser(farmerId);
            }
            redirect.addFlashAttribute("successMsg", "Farmer details updated successfully.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", "Update failed: " + e.getMessage());
        }
        return "redirect:/admin";
    }

    /**
     * POST /admin/delete
     *
     * @param farmerId
     * @param redirect
     * @return
     */
    @PostMapping("/delete")
    public String deleteFarmer(@RequestParam(required = false) Long farmerId,
            RedirectAttributes redirect) {
        if (farmerId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid farmer ID.");
            return "redirect:/admin";
        }
        try {
            userService.deleteFarmer(farmerId);
            redirect.addFlashAttribute("successMsg", "Farmer removed from the system.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", "Delete failed: " + e.getMessage());
        }
        return "redirect:/admin";
    }

    // ══════════════════════════════════════════════════════════════════════
    // REPORTS — 4 reports, one per member (Assessment 4 requirement)
    // Each report: multi-table, filterable, default values, exportable
    // ══════════════════════════════════════════════════════════════════════
    /**
     * Report 1 (Member 4): Procurement Log — all orders with buyer + produce
     * details.Filter: status (default=ALL), date range (default=current month).
     *
     * @param status
     * @param model
     * @param from
     * @param to
     * @return
     */
    @GetMapping("/reports/procurement")
    public String reportProcurement(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Model model) {
        try {
            if (from == null) {
                from = LocalDate.now().withDayOfMonth(1);
            }
            if (to == null) {
                to = LocalDate.now();
            }
            LocalDateTime fromDateTime = from.atStartOfDay();
            LocalDateTime toDateTime = to.plusDays(1).atStartOfDay().minusNanos(1);
            List<Order> orders = Objects.requireNonNullElse(
                    reportService.getOrdersByStatusAndDate(status, fromDateTime, toDateTime), Collections.emptyList());
            model.addAttribute("orders", orders);
            model.addAttribute("statusFilter", status != null ? status : "ALL");
            model.addAttribute("from", from);
            model.addAttribute("to", to);
            model.addAttribute("totalValue", orders.stream()
                    .filter(Objects::nonNull)
                    .map(o -> Objects.requireNonNullElse(o.getTotalPrice(), java.math.BigDecimal.ZERO))
                    .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
            model.addAttribute("reportTitle", "Procurement Log Report");
        } catch (Exception e) {
            model.addAttribute("errorMsg", "Could not load Procurement Log: " + e.getMessage());
            model.addAttribute("orders", Collections.emptyList());
            model.addAttribute("reportTitle", "Procurement Log Report");
        }
        return "report_procurement";
    }

    /**
     * Report 2 (Member 3): Market Supply Report — active produce with farmer
     * info.Filter: category (default=ALL), province (default=ALL).
     *
     * @param category
     * @param model
     * @param province
     * @return
     */
    @GetMapping("/reports/supply")
    public String reportSupply(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String province,
            Model model) {
        try {
            List<Produce> listings = Objects.requireNonNullElse(
                    reportService.getProduceByFilter(category, province), Collections.emptyList());
            model.addAttribute("listings", listings);
            model.addAttribute("categoryFilter", category != null ? category : "ALL");
            model.addAttribute("provinceFilter", province != null ? province : "ALL");
            model.addAttribute("reportTitle", "Market Supply Report");
            model.addAttribute("totalQty", listings.stream()
                    .filter(Objects::nonNull)
                    .mapToInt(p -> p.getQuantityAvailable() != null ? p.getQuantityAvailable() : 0).sum());
        } catch (Exception e) {
            model.addAttribute("errorMsg", "Could not load Market Supply Report: " + e.getMessage());
            model.addAttribute("listings", Collections.emptyList());
            model.addAttribute("reportTitle", "Market Supply Report");
        }
        return "report_supply";
    }

    /**
     * Report 3 (Member 2): Farmer Performance Report — farmer + their listings
     * + order counts.Filter: verified status (default=VERIFIED), province
     * (default=ALL).
     *
     * @param verifiedOnly
     * @param model
     * @param province
     * @return
     */
    @GetMapping("/reports/farmers")
    public String reportFarmers(
            @RequestParam(required = false, defaultValue = "false") boolean verifiedOnly,
            @RequestParam(required = false) String province,
            Model model) {
        try {
            List<User> farmers = Objects.requireNonNullElse(
                    reportService.getFarmerReport(verifiedOnly, province), Collections.emptyList());
            List<Produce> listings = Objects.requireNonNullElse(
                    reportService.getAllActiveListings(), Collections.emptyList());
            List<Order> orders = Objects.requireNonNullElse(
                    reportService.getAllOrders(), Collections.emptyList());
            Map<Long, Long> listingCounts = listings.stream()
                    .filter(Objects::nonNull)
                    .filter(p -> p.getFarmer() != null && p.getFarmer().getId() != null)
                    .collect(Collectors.groupingBy(p -> p.getFarmer().getId(), Collectors.counting()));
            Map<Long, Long> orderCounts = orders.stream()
                    .filter(Objects::nonNull)
                    .filter(o -> o.getProduce() != null && o.getProduce().getFarmer() != null
                    && o.getProduce().getFarmer().getId() != null)
                    .collect(Collectors.groupingBy(o -> o.getProduce().getFarmer().getId(), Collectors.counting()));
            model.addAttribute("farmers", farmers);
            model.addAttribute("listingCounts", listingCounts);
            model.addAttribute("orderCounts", orderCounts);
            model.addAttribute("verifiedOnly", verifiedOnly);
            model.addAttribute("provinceFilter", province != null ? province : "ALL");
            model.addAttribute("reportTitle", "Farmer Performance Report");
        } catch (Exception e) {
            model.addAttribute("errorMsg", "Could not load Farmer Performance Report: " + e.getMessage());
            model.addAttribute("farmers", Collections.emptyList());
            model.addAttribute("reportTitle", "Farmer Performance Report");
        }
        return "report_farmers";
    }

    /**
     * Report 4 (Member 1): Summary Dashboard — management overview.Counts,
     * totals, averages across all entities.No filter needed — always current.
     *
     * @param model
     * @return
     */
    @GetMapping("/reports/summary")
    public String reportSummary(Model model) {
        try {
            List<Produce> activeListings = Objects.requireNonNullElse(
                    reportService.getAllActiveListings(), Collections.emptyList());
            List<Order> recentOrders = Objects.requireNonNullElse(
                    reportService.getRecentOrders(10), Collections.emptyList());
            List<Produce> topProduce = Objects.requireNonNullElse(
                    reportService.getTopProduceByOrders(5), Collections.emptyList());
            List<Order> allOrders = Objects.requireNonNullElse(
                    reportService.getAllOrders(), Collections.emptyList());
            Map<Long, Long> topProduceOrderCounts = allOrders.stream()
                    .filter(Objects::nonNull)
                    .filter(o -> o.getProduce() != null && o.getProduce().getId() != null)
                    .collect(Collectors.groupingBy(o -> o.getProduce().getId(), Collectors.counting()));
            model.addAttribute("totalFarmers", reportService.countFarmers());
            model.addAttribute("pendingFarmers", reportService.countPending());
            model.addAttribute("totalListings", activeListings.size());
            model.addAttribute("totalOrders", reportService.countOrders());
            model.addAttribute("totalBuyers", reportService.countBuyers());
            model.addAttribute("recentOrders", recentOrders);
            model.addAttribute("topProduce", topProduce);
            model.addAttribute("topProduceOrderCounts", topProduceOrderCounts);
            model.addAttribute("reportTitle", "Management Summary Report");
        } catch (Exception e) {
            model.addAttribute("errorMsg", "Could not load Management Summary: " + e.getMessage());
            model.addAttribute("reportTitle", "Management Summary Report");
        }
        return "report_summary";
    }

    /**
     * GET /admin/reports — main reports landing page
     *
     * @param auth
     * @param model
     * @return
     */
    @GetMapping("/reports")
    public String reportsPage(Authentication auth, Model model) {
        try {
            model.addAttribute("pageUser", auth != null ? auth.getName() : "Admin");
            model.addAttribute("allOrders", Objects.requireNonNullElse(
                    reportService.getAllOrders(), Collections.emptyList()));
            model.addAttribute("allListings", Objects.requireNonNullElse(
                    reportService.getAllActiveListings(), Collections.emptyList()));
            model.addAttribute("verifiedFarmers", Objects.requireNonNullElse(
                    reportService.getVerifiedFarmers(), Collections.emptyList()));
            model.addAttribute("pendingFarmers", Objects.requireNonNullElse(
                    reportService.getPendingFarmers(), Collections.emptyList()));
            model.addAttribute("pendingCount", reportService.countPending());
            model.addAttribute("totalOrders", reportService.countOrders());
            model.addAttribute("activeFarmers", reportService.countActiveFarmers());
        } catch (Exception e) {
            model.addAttribute("errorMsg", "Could not load reports page: " + e.getMessage());
            model.addAttribute("pageUser", auth != null ? auth.getName() : "Admin");
        }
        return "reports";
    }
}
