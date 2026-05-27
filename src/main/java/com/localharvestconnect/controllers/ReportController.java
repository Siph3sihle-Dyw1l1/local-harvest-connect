package com.localharvestconnect.controllers;

import com.localharvestconnect.models.User;
import com.localharvestconnect.services.ReportService;
import com.localharvestconnect.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * ReportController — handles report generation requests from admins. GET
 * rendering of reports is handled by AdminController (/admin/reports). This
 * controller handles the POST (save/export) action.
 */
@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;
    private final UserService userService;

    public ReportController(ReportService reportService, UserService userService) {
        this.reportService = reportService;
        this.userService = userService;
    }

    /**
     * POST /reports/generate — save a report record and trigger export
     *
     * @param reportType
     * @param summary
     * @param auth
     * @param redirect
     * @return
     */
    @PostMapping("/generate")
    public String generateReport(
            @RequestParam String reportType,
            @RequestParam(required = false) String summary,
            Authentication auth,
            RedirectAttributes redirect) {
        try {
            if (auth == null || auth.getName() == null) {
                throw new IllegalStateException("Authenticated admin is required.");
            }
            User admin = userService.findByUsername(auth.getName());
            reportService.saveReport(reportType, admin, summary);
            redirect.addFlashAttribute("successMsg",
                    reportType + " report generated successfully.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", "Report failed: " + e.getMessage());
        }
        return "redirect:/admin/reports";
    }
}
