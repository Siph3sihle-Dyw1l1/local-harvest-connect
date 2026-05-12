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
import java.util.List;

/**
 *
 * @author S DYWILI
 */
@Controller
@RequestMapping("/admin/reports")
public class ReportExportController {

    private final ReportService reportService;

    public ReportExportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/{type}/export")
    public ResponseEntity<byte[]> exportReport(@PathVariable String type, @RequestParam(defaultValue = "csv") String format) {
        StringBuilder csv = new StringBuilder();
        String filename = type + "_report.csv";

        switch (type.toLowerCase()) {
            case "farmers":
                csv.append("ID Number,Full Name,Email,Province,Verified Status\\n");
                List<User> farmers = reportService.getVerifiedFarmers(); // You can adapt this to fetch all if preferred
                for (User f : farmers) {
                    csv.append(String.format("%s,%s,%s,%s,%s\\n",
                            f.getIdDocument(), f.getFullName(), f.getEmail(), f.getProvince(), f.isVerified() ? "Verified" : "Pending"));
                }
                break;

            case "procurement":
                csv.append("Order ID,Buyer Name,Produce,Farmer,Qty,Total Price,Status\\n");
                List<Order> orders = reportService.getAllOrders();
                for (Order o : orders) {
                    csv.append(String.format("ORD-%d,%s,%s,%s,%d,R%.2f,%s\\n",
                            o.getId(), o.getBuyer().getFullName(), o.getProduce().getCropName(),
                            o.getProduce().getFarmer().getFullName(), o.getQuantityRequested(),
                            o.getTotalPrice(), o.getStatus()));
                }
                break;

            case "supply":
                csv.append("Produce ID,Crop Name,Category,Farmer,Available Qty,Price/kg\\n");
                List<Produce> supply = reportService.getAllActiveListings();
                for (Produce p : supply) {
                    csv.append(String.format("%d,%s,%s,%s,%d,R%.2f\\n",
                            p.getId(), p.getCropName(), p.getCategory(), p.getFarmer().getFullName(),
                            p.getQuantityAvailable(), p.getPricePerKg()));
                }
                break;

            case "summary":
                // For the summary, we can export the top produce list
                csv.append("Crop Name,Category,Farmer,Available Qty,Price/kg\\n");
                List<Produce> topProduce = reportService.getTopProduceByOrders(10);
                for (Produce p : topProduce) {
                    csv.append(String.format("%s,%s,%s,%d,R%.2f\\n",
                            p.getCropName(), p.getCategory(), p.getFarmer().getFullName(),
                            p.getQuantityAvailable(), p.getPricePerKg()));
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
}
