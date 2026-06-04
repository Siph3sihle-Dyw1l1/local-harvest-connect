package com.localharvestconnect.controllers;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.services.OrderService;
import com.localharvestconnect.services.ProduceService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Value("${payfast.merchant.id}")
    private String merchantId;

    @Value("${payfast.merchant.key}")
    private String merchantKey;

    @Value("${payfast.passphrase:}")
    private String passphrase;

    @Value("${payfast.sandbox}")
    private boolean sandbox;

    @Value("${payfast.notify.url}")
    private String notifyUrl;

    private final ProduceService produceService;
    private final OrderService orderService;

    public PaymentController(ProduceService produceService, OrderService orderService) {
        this.produceService = produceService;
        this.orderService = orderService;
    }

    /**
     * Returns JSON with all PayFast fields + signature + action URL. The
     * frontend then builds a hidden <form> and POSTs directly to PayFast. POST
     * avoids URL-decode/re-encode issues that break GET-based signature
     * verification.
     */
    @PostMapping("/create-checkout-session")
    public ResponseEntity<Map<String, Object>> createCheckoutSession(
            @RequestBody List<Map<String, Object>> cartItems,
            Authentication auth) {
        try {
            // 1. Calculate total from DATABASE
            BigDecimal total = BigDecimal.ZERO;
            for (Map<String, Object> item : cartItems) {
                Long produceId = Long.valueOf(item.get("produceId").toString());
                Integer qty = Integer.valueOf(item.get("qty").toString());
                Produce produce = produceService.findById(produceId);
                total = total.add(produce.getPricePerKg().multiply(BigDecimal.valueOf(qty)));
            }

            // 2. Save pending orders
            List<Long> orderIds = new ArrayList<>();
            for (Map<String, Object> item : cartItems) {
                Long produceId = Long.valueOf(item.get("produceId").toString());
                Integer qty = Integer.valueOf(item.get("qty").toString());
                Order order = orderService.createPendingOrder(produceId, qty, auth.getName());
                orderIds.add(order.getId());
            }

            String paymentId = orderIds.stream()
                    .map(String::valueOf)
                    .reduce((a, b) -> a + "-" + b)
                    .orElse("0");

            // 3. Build fields — order matters for signature
            Map<String, String> fields = new LinkedHashMap<>();
            fields.put("merchant_id", merchantId.trim());
            fields.put("merchant_key", merchantKey.trim());
            fields.put("return_url", "https://local-harvest-connect.onrender.com/marketplace?success=true");
            fields.put("cancel_url", "https://local-harvest-connect.onrender.com/marketplace?cancel=true");
            fields.put("notify_url", notifyUrl.trim());
            fields.put("m_payment_id", paymentId);
            fields.put("amount", total.setScale(2, RoundingMode.HALF_UP).toPlainString());
            fields.put("item_name", "Local Harvest Connect Order");

            // 4. Generate signature
            fields.put("signature", generateSignature(fields));

            // 5. Return fields + action URL as JSON for the frontend to POST
            String actionUrl = sandbox
                    ? "https://sandbox.payfast.co.za/eng/process"
                    : "https://www.payfast.co.za/eng/process";

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("actionUrl", actionUrl);
            response.put("fields", fields);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Payment Error: " + e.getMessage()));
        }
    }

    private String generateSignature(Map<String, String> data) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : data.entrySet()) {
            String val = e.getValue() == null ? "" : e.getValue().trim();
            if (!val.isEmpty()) {
                sb.append(e.getKey())
                        .append("=")
                        .append(URLEncoder.encode(val, StandardCharsets.UTF_8))
                        .append("&");
            }
        }

        boolean hasPassphrase = passphrase != null && !passphrase.trim().isEmpty();
        if (!hasPassphrase) {
            if (sb.length() > 0) {
                sb.setLength(sb.length() - 1);
            }
        } else {
            sb.append("passphrase=")
                    .append(URLEncoder.encode(passphrase.trim(), StandardCharsets.UTF_8));
        }

        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] hash = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}
