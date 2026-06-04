package com.localharvestconnect.controllers;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.services.OrderService;
import com.localharvestconnect.services.ProduceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RestController
@RequestMapping("/api/payments")
public class MockPaymentController {

    private final ProduceService produceService;
    private final OrderService orderService;

    public MockPaymentController(ProduceService produceService, OrderService orderService) {
        this.produceService = produceService;
        this.orderService = orderService;
    }

    /**
     * Mock checkout — creates pending orders and returns the total.Orders stay
     * as PENDING until the farmer approves them manually.No external payment
     * gateway involved.
     *
     * @param cartItems
     * @param auth
     * @return
     */
    @PostMapping("/mock-checkout")
    public ResponseEntity<Map<String, Object>> mockCheckout(
            @RequestBody List<Map<String, Object>> cartItems,
            Authentication auth) {
        try {
            BigDecimal total = BigDecimal.ZERO;

            // 1. Validate + calculate total from DB prices (never trust client prices)
            for (Map<String, Object> item : cartItems) {
                Long produceId = Long.valueOf(item.get("produceId").toString());
                Integer qty = Integer.valueOf(item.get("qty").toString());
                Produce produce = produceService.findById(produceId);
                total = total.add(produce.getPricePerKg().multiply(BigDecimal.valueOf(qty)));
            }

            // 2. Create pending orders — farmer must approve each one manually
            List<Long> orderIds = new ArrayList<>();
            for (Map<String, Object> item : cartItems) {
                Long produceId = Long.valueOf(item.get("produceId").toString());
                Integer qty = Integer.valueOf(item.get("qty").toString());
                Order order = orderService.createPendingOrder(produceId, qty, auth.getName());
                orderIds.add(order.getId());
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("success", true);
            response.put("total", total.setScale(2, RoundingMode.HALF_UP).toPlainString());
            response.put("orderIds", orderIds);
            response.put("message", "Payment successful! Your orders are awaiting farmer confirmation.");
            return ResponseEntity.ok(response);

        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "error", "Checkout failed: " + e.getMessage()));
        }
    }
}
