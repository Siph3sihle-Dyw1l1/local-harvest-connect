package com.localharvestconnect.controllers;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.services.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ExportController — handles CSV and PDF export for all 4 reports.
 * Assessment 4 & 5: each report must be exportable to another format.
 * CSV is fully implemented. PDF uses browser print for simplicity.
 */
@Controller
@RequestMapping("/admin/reports")
public class ExportController {

    private final ReportService reportService;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    public ExportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /** Export Procurement Log as CSV */
    @GetMapping("/procurement/export")
    public void exportProcurement(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) String status,
            HttpServletResponse response) throws IOException {

        List<Order> orders = reportService.getOrdersByStatusAndDate(
                status, LocalDateTime.now().minusMonths(1), LocalDateTime.now());

        if ("csv".equalsIgnoreCase(format)) {
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"procurement_log_" + today() + ".csv\"");
            PrintWriter w = response.getWriter();
            w.println("Order ID,Buyer,Email,Product,Farmer,Qty (kg),Unit Price (R),Total (R),Status,Order Date");
            for (Order o : orders) {
                w.printf("ORD-%d,\"%s\",\"%s\",\"%s\",\"%s\",%d,%.2f,%.2f,%s,%s%n",
                        o.getId(),
                        o.getBuyer().getFullName(),
                        nvl(o.getBuyer().getEmail()),
                        o.getProduce().getCropName(),
                        o.getProduce().getFarmer().getFullName(),
                        o.getQuantityRequested(),
                        o.getProduce().getPricePerKg(),
                        o.getTotalPrice(),
                        o.getStatus(),
                        o.getOrderDate().format(FMT));
            }
        } else {
            // PDF: redirect back with print flag — browser handles print to PDF
            response.sendRedirect("/admin/reports/procurement?print=true");
        }
    }

    /** Export Market Supply as CSV */
    @GetMapping("/supply/export")
    public void exportSupply(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String province,
            HttpServletResponse response) throws IOException {

        List<Produce> listings = reportService.getProduceByFilter(category, province);

        if ("csv".equalsIgnoreCase(format)) {
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"market_supply_" + today() + ".csv\"");
            PrintWriter w = response.getWriter();
            w.println("Listing ID,Crop Name,Category,Grade,Farmer,Province,Location,Qty (kg),Price/kg (R),AI Price (R),Listed Date");
            for (Produce p : listings) {
                w.printf("LST-%d,\"%s\",\"%s\",%s,\"%s\",\"%s\",\"%s\",%d,%.2f,%s,%s%n",
                        p.getId(),
                        p.getCropName(),
                        nvl(p.getCategory()),
                        nvl(p.getGrade()),
                        p.getFarmer().getFullName(),
                        nvl(p.getFarmer().getProvince()),
                        nvl(p.getLocation()),
                        p.getQuantityAvailable() != null ? p.getQuantityAvailable() : 0,
                        p.getPricePerKg(),
                        p.getAiSuggestedPrice() != null ? String.format("%.2f", p.getAiSuggestedPrice()) : "N/A",
                        p.getListedDate().format(FMT));
            }
        } else {
            response.sendRedirect("/admin/reports/supply?print=true");
        }
    }

    /** Export Farmer Report as CSV */
    @GetMapping("/farmers/export")
    public void exportFarmers(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(defaultValue = "true") boolean verifiedOnly,
            @RequestParam(required = false) String province,
            HttpServletResponse response) throws IOException {

        List<User> farmers = reportService.getFarmerReport(verifiedOnly, province);

        if ("csv".equalsIgnoreCase(format)) {
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"farmer_report_" + today() + ".csv\"");
            PrintWriter w = response.getWriter();
            w.println("Farmer ID,Full Name,Email,Phone,Province,GPS,Farm Size,Verified,Active,Registered");
            for (User f : farmers) {
                w.printf("FRM-%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%s,%s,%s%n",
                        f.getId(),
                        f.getFullName(),
                        nvl(f.getEmail()),
                        nvl(f.getPhone()),
                        nvl(f.getProvince()),
                        nvl(f.getGpsLocation()),
                        nvl(f.getOrganisationSize()),
                        f.isVerified() ? "Yes" : "No",
                        f.isActive()   ? "Yes" : "No",
                        f.getRegisteredDate().format(FMT));
            }
        } else {
            response.sendRedirect("/admin/reports/farmers?print=true");
        }
    }

    /** Export Management Summary as CSV */
    @GetMapping("/summary/export")
    public void exportSummary(
            @RequestParam(defaultValue = "pdf") String format,
            HttpServletResponse response) throws IOException {

        if ("csv".equalsIgnoreCase(format)) {
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"summary_report_" + today() + ".csv\"");
            PrintWriter w = response.getWriter();
            w.println("Metric,Value");
            w.printf("Verified Farmers,%d%n",  reportService.countActiveFarmers());
            w.printf("Pending Verifications,%d%n", reportService.countPending());
            w.printf("Active Listings,%d%n",   reportService.getAllActiveListings().size());
            w.printf("Total Orders,%d%n",       reportService.countOrders());
            w.printf("Registered Buyers,%d%n",  reportService.countBuyers());
            w.printf("Report Date,%s%n",        today());
        } else {
            response.sendRedirect("/admin/reports/summary?print=true");
        }
    }

    private String today() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    private String nvl(String s) {
        return s != null ? s.replace("\"","'") : "";
    }
}
