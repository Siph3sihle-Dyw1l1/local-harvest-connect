package com.localharvestconnect.controllers;

import com.localharvestconnect.services.ReportService;
import com.localharvestconnect.services.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService   userService;
    private final ReportService reportService;

    public AdminController(UserService userService, ReportService reportService) {
        this.userService   = userService;
        this.reportService = reportService;
    }

    /** GET /admin */
    @GetMapping({"", "/"})
    public String adminHome(Model model) {
        model.addAttribute("pendingFarmers", reportService.getFarmerReport(false, null));
        model.addAttribute("pendingCount",   userService.countPending());
        model.addAttribute("activeFarmers",  reportService.getVerifiedFarmers().size());
        model.addAttribute("totalOrders",    reportService.countOrders());
        model.addAttribute("rejectedCount",  reportService.countRejected());
        return "admin";
    }

    /** POST /admin/approve */
    @PostMapping("/approve")
    public String approveFarmer(@RequestParam Long farmerId,
                                RedirectAttributes redirect) {
        if (farmerId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid farmer ID.");
            return "redirect:/admin";
        }
        try {
            userService.approveFarmer(farmerId);
            redirect.addFlashAttribute("successMsg", "Farmer approved and granted Marketplace access.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Approval failed: " + e.getMessage());
        }
        return "redirect:/admin";
    }

    /** POST /admin/reject */
    @PostMapping("/reject")
    public String rejectFarmer(@RequestParam Long farmerId,
                               RedirectAttributes redirect) {
        if (farmerId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid farmer ID.");
            return "redirect:/admin";
        }
        try {
            userService.deactivateUser(farmerId);
            redirect.addFlashAttribute("successMsg", "Farmer rejected and account deactivated.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Rejection failed: " + e.getMessage());
        }
        return "redirect:/admin";
    }

    /** POST /admin/edit */
    @PostMapping("/edit")
    public String editFarmer(
            @RequestParam Long farmerId,
            @RequestParam String fullName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String gpsLocation,
            RedirectAttributes redirect) {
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
            redirect.addFlashAttribute("successMsg", "Farmer details updated successfully.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Update failed: " + e.getMessage());
        }
        return "redirect:/admin";
    }

    /** POST /admin/delete */
    @PostMapping("/delete")
    public String deleteFarmer(@RequestParam Long farmerId,
                               RedirectAttributes redirect) {
        if (farmerId == null) {
            redirect.addFlashAttribute("errorMsg", "Invalid farmer ID.");
            return "redirect:/admin";
        }
        try {
            userService.deleteFarmer(farmerId);
            redirect.addFlashAttribute("successMsg", "Farmer removed from the system.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", "Delete failed: " + e.getMessage());
        }
        return "redirect:/admin";
    }

    // ══════════════════════════════════════════════════════════════════════
    // REPORTS — 4 reports, one per member (Assessment 4 requirement)
    // Each report: multi-table, filterable, default values, exportable
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Report 1 (Member 4): Procurement Log — all orders with buyer + produce details.
     * Filter: status (default=ALL), date range (default=current month).
     */
    @GetMapping("/reports/procurement")
    public String reportProcurement(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            Model model) {
        if (from == null) from = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        if (to   == null) to   = LocalDateTime.now();
        var orders = reportService.getOrdersByStatusAndDate(status, from, to);
        model.addAttribute("orders",       orders);
        model.addAttribute("statusFilter", status != null ? status : "ALL");
        model.addAttribute("from",         from);
        model.addAttribute("to",           to);
        model.addAttribute("totalValue",   orders.stream()
                .map(o -> o.getTotalPrice())
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        model.addAttribute("reportTitle",  "Procurement Log Report");
        return "report_procurement";
    }

    /**
     * Report 2 (Member 3): Market Supply Report — active produce with farmer info.
     * Filter: category (default=ALL), province (default=ALL).
     */
    @GetMapping("/reports/supply")
    public String reportSupply(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String province,
            Model model) {
        var listings = reportService.getProduceByFilter(category, province);
        model.addAttribute("listings",        listings);
        model.addAttribute("categoryFilter",  category != null ? category : "ALL");
        model.addAttribute("provinceFilter",  province != null ? province : "ALL");
        model.addAttribute("reportTitle",     "Market Supply Report");
        model.addAttribute("totalQty",        listings.stream()
                .mapToInt(p -> p.getQuantityAvailable() != null ? p.getQuantityAvailable() : 0).sum());
        return "report_supply";
    }

    /**
     * Report 3 (Member 2): Farmer Performance Report — farmer + their listings + order counts.
     * Filter: verified status (default=VERIFIED), province (default=ALL).
     */
    @GetMapping("/reports/farmers")
    public String reportFarmers(
            @RequestParam(required = false, defaultValue = "true") boolean verifiedOnly,
            @RequestParam(required = false) String province,
            Model model) {
        var farmers = reportService.getFarmerReport(verifiedOnly, province);
        model.addAttribute("farmers",       farmers);
        model.addAttribute("verifiedOnly",  verifiedOnly);
        model.addAttribute("provinceFilter",province != null ? province : "ALL");
        model.addAttribute("reportTitle",   "Farmer Performance Report");
        return "report_farmers";
    }

    /**
     * Report 4 (Member 1): Summary Dashboard — management overview.
     * Counts, totals, averages across all entities. No filter needed — always current.
     */
    @GetMapping("/reports/summary")
    public String reportSummary(Model model) {
        model.addAttribute("totalFarmers",     reportService.countActiveFarmers());
        model.addAttribute("pendingFarmers",   reportService.countPending());
        model.addAttribute("totalListings",    reportService.getAllActiveListings().size());
        model.addAttribute("totalOrders",      reportService.countOrders());
        model.addAttribute("totalBuyers",      reportService.countBuyers());
        model.addAttribute("recentOrders",     reportService.getRecentOrders(10));
        model.addAttribute("topProduce",       reportService.getTopProduceByOrders(5));
        model.addAttribute("reportTitle",      "Management Summary Report");
        return "report_summary";
    }

    /** GET /admin/reports — main reports landing page */
    @GetMapping("/reports")
    public String reportsPage(Authentication auth, Model model) {
        model.addAttribute("allOrders",       reportService.getAllOrders());
        model.addAttribute("allListings",     reportService.getAllActiveListings());
        model.addAttribute("verifiedFarmers", reportService.getVerifiedFarmers());
        model.addAttribute("pendingFarmers",  reportService.getPendingFarmers());
        model.addAttribute("pendingCount",    reportService.countPending());
        model.addAttribute("totalOrders",     reportService.countOrders());
        model.addAttribute("activeFarmers",   reportService.countActiveFarmers());
        return "reports";
    }
}
