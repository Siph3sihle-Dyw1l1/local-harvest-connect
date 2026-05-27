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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * ExportController — handles CSV and PDF export for all 4 reports. Assessment 4
 * & 5: each report must be exportable to another format. CSV is fully
 * implemented. PDF uses browser print for simplicity.
 */
@Controller
@RequestMapping("/admin/reports")
public class ExportController {

    private final ReportService reportService;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    public ExportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * Export Procurement Log as CSV
     *
     * @param format
     * @param status
     * @param from
     * @param to
     * @param response
     * @throws java.io.IOException
     */
    @GetMapping("/procurement/export")
    public void exportProcurement(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate to,
            HttpServletResponse response) throws IOException {
        LocalDate fromDate = from != null ? from : LocalDate.now().withDayOfMonth(1);
        LocalDate toDate = to != null ? to : LocalDate.now();

        List<Order> orders = Objects.requireNonNullElse(
                reportService.getOrdersByStatusAndDate(
                        status, fromDate.atStartOfDay(), toDate.plusDays(1).atStartOfDay().minusNanos(1)),
                Collections.emptyList());

        if ("csv".equalsIgnoreCase(format)) {
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"procurement_log_" + today() + ".csv\"");
            try (PrintWriter w = response.getWriter()) {
                w.println("Order ID,Buyer,Email,Product,Farmer,Qty (kg),Unit Price (R),Total (R),Status,Order Date");
                for (Order o : orders) {
                    if (o == null) {
                        continue;
                    }
                    User buyer = o.getBuyer();
                    Produce produce = o.getProduce();
                    User farmer = produce != null ? produce.getFarmer() : null;
                    w.printf("ORD-%s,\"%s\",\"%s\",\"%s\",\"%s\",%d,%.2f,%.2f,%s,%s%n",
                            nvl(o.getId()),
                            userName(buyer),
                            buyer != null ? nvl(buyer.getEmail()) : "",
                            produce != null ? nvl(produce.getCropName()) : "",
                            userName(farmer),
                            Objects.requireNonNullElse(o.getQuantityRequested(), 0),
                            produce != null ? amount(produce.getPricePerKg()) : BigDecimal.ZERO,
                            amount(o.getTotalPrice()),
                            nvl(o.getStatus()),
                            o.getOrderDate() != null ? o.getOrderDate().format(FMT) : "");
                }
            }
        } else {
            // PDF: redirect back with print flag — browser handles print to PDF
            response.sendRedirect("/admin/reports/procurement?print=true");
        }
    }

    /**
     * Export Market Supply as CSV
     *
     * @param format
     * @param category
     * @param province
     * @param response
     * @throws java.io.IOException
     */
    @GetMapping("/supply/export")
    public void exportSupply(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String province,
            HttpServletResponse response) throws IOException {

        List<Produce> listings = Objects.requireNonNullElse(
                reportService.getProduceByFilter(category, province), Collections.emptyList());

        if ("csv".equalsIgnoreCase(format)) {
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"market_supply_" + today() + ".csv\"");
            try (PrintWriter w = response.getWriter()) {
                w.println("Listing ID,Crop Name,Category,Grade,Farmer,Province,Location,Qty (kg),Price/kg (R),AI Price (R),Listed Date");
                for (Produce p : listings) {
                    if (p == null) {
                        continue;
                    }
                    User farmer = p.getFarmer();
                    w.printf("LST-%s,\"%s\",\"%s\",%s,\"%s\",\"%s\",\"%s\",%d,%.2f,%s,%s%n",
                            nvl(p.getId()),
                            nvl(p.getCropName()),
                            nvl(p.getCategory()),
                            nvl(p.getGrade()),
                            userName(farmer),
                            farmer != null ? nvl(farmer.getProvince()) : "",
                            nvl(p.getLocation()),
                            p.getQuantityAvailable() != null ? p.getQuantityAvailable() : 0,
                            amount(p.getPricePerKg()),
                            p.getAiSuggestedPrice() != null ? String.format("%.2f", p.getAiSuggestedPrice()) : "N/A",
                            p.getListedDate() != null ? p.getListedDate().format(FMT) : "");
                }
            }
        } else {
            response.sendRedirect("/admin/reports/supply?print=true");
        }
    }

    /**
     * Export Farmer Report as CSV
     *
     * @param format
     * @param verifiedOnly
     * @param province
     * @param response
     * @throws java.io.IOException
     */
    @GetMapping("/farmers/export")
    public void exportFarmers(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(defaultValue = "true") boolean verifiedOnly,
            @RequestParam(required = false) String province,
            HttpServletResponse response) throws IOException {

        List<User> farmers = Objects.requireNonNullElse(
                reportService.getFarmerReport(verifiedOnly, province), Collections.emptyList());

        if ("csv".equalsIgnoreCase(format)) {
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"farmer_report_" + today() + ".csv\"");
            try (PrintWriter w = response.getWriter()) {
                w.println("Farmer ID,Full Name,Email,Phone,Province,GPS,Farm Size,Verified,Active,Registered");
                for (User f : farmers) {
                    if (f == null) {
                        continue;
                    }
                    w.printf("FRM-%s,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%s,%s,%s%n",
                            nvl(f.getId()),
                            nvl(f.getFullName()),
                            nvl(f.getEmail()),
                            nvl(f.getPhone()),
                            nvl(f.getProvince()),
                            nvl(f.getGpsLocation()),
                            nvl(f.getOrganisationSize()),
                            f.isVerified() ? "Yes" : "No",
                            f.isActive() ? "Yes" : "No",
                            f.getRegisteredDate() != null ? f.getRegisteredDate().format(FMT) : "");
                }
            }
        } else {
            response.sendRedirect("/admin/reports/farmers?print=true");
        }
    }

    /**
     * Export Management Summary as CSV
     *
     * @param format
     * @param response
     * @throws java.io.IOException
     */
    @GetMapping("/summary/export")
    public void exportSummary(
            @RequestParam(defaultValue = "pdf") String format,
            HttpServletResponse response) throws IOException {

        if ("csv".equalsIgnoreCase(format)) {
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"summary_report_" + today() + ".csv\"");
            try (PrintWriter w = response.getWriter()) {
                w.println("Metric,Value");
                w.printf("Total Farmers,%d%n", reportService.countFarmers());
                w.printf("Pending Verifications,%d%n", reportService.countPending());
                w.printf("Active Listings,%d%n", Objects.requireNonNullElse(
                        reportService.getAllActiveListings(), Collections.emptyList()).size());
                w.printf("Total Orders,%d%n", reportService.countOrders());
                w.printf("Registered Buyers,%d%n", reportService.countBuyers());
                w.printf("Report Date,%s%n", today());
            }
        } else {
            response.sendRedirect("/admin/reports/summary?print=true");
        }
    }

    private String today() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    private BigDecimal amount(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private String userName(User user) {
        return user != null ? nvl(user.getFullName()) : "";
    }

    private String nvl(Object value) {
        return value != null ? value.toString().replace("\"", "'") : "";
    }
}
