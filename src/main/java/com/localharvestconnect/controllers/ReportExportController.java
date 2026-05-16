package com.localharvestconnect.controllers;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.services.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author S DYWILI
 */
@Controller
@RequestMapping("/admin/reports/export")
public class ReportExportController {

    private final ReportService reportService;

    public ReportExportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/{type}")
    public ResponseEntity<byte[]> exportReport(@PathVariable String type, @RequestParam(defaultValue = "csv") String format) {
        StringBuilder csv = new StringBuilder();
        String filename = type + "_report.csv";

        switch (type.toLowerCase()) {
            case "farmers":
                csv.append("ID Number,Full Name,Email,Province,Verified Status\\n");
                List<User> farmers = Objects.requireNonNullElse(
                        reportService.getVerifiedFarmers(), Collections.emptyList()); // You can adapt this to fetch all if preferred
                for (User f : farmers) {
                    if (f == null) {
                        continue;
                    }
                    csv.append(String.format("%s,%s,%s,%s,%s\\n",
                            nvl(f.getIdDocument()), nvl(f.getFullName()), nvl(f.getEmail()),
                            nvl(f.getProvince()), f.isVerified() ? "Verified" : "Pending"));
                }
                break;

            case "procurement":
                csv.append("Order ID,Buyer Name,Produce,Farmer,Qty,Total Price,Status\\n");
                List<Order> orders = Objects.requireNonNullElse(
                        reportService.getAllOrders(), Collections.emptyList());
                for (Order o : orders) {
                    if (o == null) {
                        continue;
                    }
                    Produce produce = o.getProduce();
                    User buyer = o.getBuyer();
                    User farmer = produce != null ? produce.getFarmer() : null;
                    csv.append(String.format("ORD-%d,%s,%s,%s,%d,R%.2f,%s\\n",
                            o.getId(), buyer != null ? nvl(buyer.getFullName()) : "",
                            produce != null ? nvl(produce.getCropName()) : "",
                            farmer != null ? nvl(farmer.getFullName()) : "",
                            Objects.requireNonNullElse(o.getQuantityRequested(), 0),
                            amount(o.getTotalPrice()), nvl(o.getStatus())));
                }
                break;

            case "supply":
                csv.append("Produce ID,Crop Name,Category,Farmer,Available Qty,Price/kg\\n");
                List<Produce> supply = Objects.requireNonNullElse(
                        reportService.getAllActiveListings(), Collections.emptyList());
                for (Produce p : supply) {
                    if (p == null) {
                        continue;
                    }
                    User farmer = p.getFarmer();
                    csv.append(String.format("%d,%s,%s,%s,%d,R%.2f\\n",
                            p.getId(), nvl(p.getCropName()), nvl(p.getCategory()),
                            farmer != null ? nvl(farmer.getFullName()) : "",
                            Objects.requireNonNullElse(p.getQuantityAvailable(), 0), amount(p.getPricePerKg())));
                }
                break;

            case "summary":
                // For the summary, we can export the top produce list
                csv.append("Crop Name,Category,Farmer,Available Qty,Price/kg\\n");
                List<Produce> topProduce = Objects.requireNonNullElse(
                        reportService.getTopProduceByOrders(10), Collections.emptyList());
                for (Produce p : topProduce) {
                    if (p == null) {
                        continue;
                    }
                    User farmer = p.getFarmer();
                    csv.append(String.format("%s,%s,%s,%d,R%.2f\\n",
                            nvl(p.getCropName()), nvl(p.getCategory()),
                            farmer != null ? nvl(farmer.getFullName()) : "",
                            Objects.requireNonNullElse(p.getQuantityAvailable(), 0), amount(p.getPricePerKg())));
                }
                break;

            default:
                csv.append("Error: Unknown report type");
        }

        byte[] bytes = csv.toString().getBytes();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", filename);

        return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
    }

    private BigDecimal amount(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private String nvl(Object value) {
        return value != null ? value.toString().replace(",", " ") : "";
    }
}
