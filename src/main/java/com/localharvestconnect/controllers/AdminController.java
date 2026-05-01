package com.localharvestconnect.controllers;

import com.localharvestconnect.services.ReportService;
import com.localharvestconnect.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * AdminController — Admin-only panel.
 * Restricted to ROLE_ADMIN by SecurityConfig.
 *
 * URL mapping:
 *   GET  /admin              → admin.jsp (Verify Farmers tab)
 *   POST /admin/approve      → approve a farmer
 *   POST /admin/reject       → reject/deactivate a farmer
 *   POST /admin/edit         → update farmer details
 *   POST /admin/delete       → hard delete a farmer
 *   GET  /admin/reports      → reports.jsp
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService   userService;
    private final ReportService reportService;

    public AdminController(UserService userService, ReportService reportService) {
        this.userService   = userService;
        this.reportService = reportService;
    }

    /** GET /admin — Verify Farmers tab (default landing) */
    @GetMapping({"", "/"})
    public String adminHome(Model model) {
        model.addAttribute("pendingFarmers",  userService.getPendingFarmers());
        model.addAttribute("pendingCount",    userService.countPending());
        model.addAttribute("activeFarmers",   reportService.getVerifiedFarmers().size());
        model.addAttribute("totalOrders",     reportService.countOrders());
        return "admin";  // → WEB-INF/views/admin.jsp
    }

    /** POST /admin/approve — UPDATE isVerified = true */
    @PostMapping("/approve")
    public String approveFarmer(@RequestParam Long farmerId, RedirectAttributes redirect) {
        try {
            userService.approveFarmer(farmerId);
            redirect.addFlashAttribute("successMsg", "Farmer approved successfully.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin";
    }

    /** POST /admin/reject — UPDATE active = false */
    @PostMapping("/reject")
    public String rejectFarmer(@RequestParam Long farmerId, RedirectAttributes redirect) {
        try {
            userService.deactivateUser(farmerId);
            redirect.addFlashAttribute("successMsg", "Farmer rejected and deactivated.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin";
    }

    /** POST /admin/edit — UPDATE farmer details */
    @PostMapping("/edit")
    public String editFarmer(
            @RequestParam Long farmerId,
            @RequestParam String fullName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String gpsLocation,
            RedirectAttributes redirect) {
        try {
            userService.updateFarmer(farmerId, fullName, email, phone, province, gpsLocation);
            redirect.addFlashAttribute("successMsg", "Farmer details updated.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin";
    }

    /** POST /admin/delete — hard DELETE farmer */
    @PostMapping("/delete")
    public String deleteFarmer(@RequestParam Long farmerId, RedirectAttributes redirect) {
        try {
            userService.deleteFarmer(farmerId);
            redirect.addFlashAttribute("successMsg", "Farmer removed from system.");
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin";
    }

    /** GET /admin/reports — Reports tab */
    @GetMapping("/reports")
    public String reportsPage(Authentication auth, Model model) {
        model.addAttribute("allOrders",      reportService.getAllOrders());
        model.addAttribute("allListings",    reportService.getAllActiveListings());
        model.addAttribute("verifiedFarmers",reportService.getVerifiedFarmers());
        model.addAttribute("pendingFarmers", reportService.getPendingFarmers());
        model.addAttribute("pendingCount",   reportService.countPending());
        model.addAttribute("totalOrders",    reportService.countOrders());
        model.addAttribute("activeFarmers",  reportService.countActiveFarmers());
        return "reports";  // → WEB-INF/views/reports.jsp
    }
}
