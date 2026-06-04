package com.localharvestconnect.controllers;

import com.localharvestconnect.services.OrderService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    // PayFast sends a POST to this endpoint after payment (called ITN)
    // PayFast calls this Instant Transfer Notification (ITN) — same idea as Stripe webhooks
    @Value("${payfast.passphrase}")
    private String passphrase;

    @Value("${payfast.sandbox}")
    private boolean sandbox;

    @Value("${payfast.merchant.id}")
    private String merchantId;

    private final OrderService orderService;

    public WebhookController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ── POST /api/webhooks/payfast ─────────────────────────────────────────────
    // PayFast POSTs form data here after a successful payment
    // You must respond with HTTP 200 OK, or PayFast will retry
    @PostMapping("/payfast")
    public ResponseEntity<String> handlePayFastITN(
            @RequestParam Map<String, String> params,
            @RequestHeader(value = "X-Forwarded-For", required = false) String ipHeader) {

        try {
            // 1. Basic merchant ID check — make sure it's your account
            if (!merchantId.equals(params.get("merchant_id"))) {
                return ResponseEntity.badRequest().body("Invalid merchant");
            }

            // 2. Verify the signature PayFast sent matches what we compute
            if (!verifySignature(params)) {
                return ResponseEntity.badRequest().body("Signature mismatch");
            }

            // 3. Check payment status — only act on COMPLETE
            String paymentStatus = params.get("payment_status");
            if ("COMPLETE".equals(paymentStatus)) {
                // m_payment_id is the order IDs we stored during checkout
                // e.g. "5-6-7" for a cart of 3 items
                String mPaymentId = params.get("m_payment_id");
                if (mPaymentId != null && !mPaymentId.isEmpty()) {
                    String[] ids = mPaymentId.split("-");
                    for (String idStr : ids) {
                        try {
                            Long orderId = Long.valueOf(idStr.trim());
                            // Mark each order as APPROVED (paid)
                            orderService.markOrderPaid(orderId);
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            } else if ("CANCELLED".equals(paymentStatus) || "FAILED".equals(paymentStatus)) {
                // Optionally cancel the pending orders
                String mPaymentId = params.get("m_payment_id");
                if (mPaymentId != null) {
                    for (String idStr : mPaymentId.split("-")) {
                        try {
                            orderService.cancelOrder(Long.valueOf(idStr.trim()));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }

            // PayFast requires exactly "OK" with 200
            return ResponseEntity.ok("OK");

        } catch (Exception e) {
            // Log but still return 200 to stop PayFast retrying on unexpected errors
            System.err.println("PayFast ITN error: " + e.getMessage());
            return ResponseEntity.ok("OK");
        }
    }

    // ── Signature Verification ────────────────────────────────────────────────
    private boolean verifySignature(Map<String, String> params) throws Exception {
        // Rebuild the string PayFast used to generate its signature
        // Skip the signature field itself
        StringBuilder sb = new StringBuilder();
        params.entrySet().stream()
                .filter(e -> !e.getKey().equals("signature"))
                .filter(e -> e.getValue() != null && !e.getValue().isEmpty())
                .sorted(Map.Entry.comparingByKey()) // PayFast sends fields alphabetically
                .forEach(e -> {
                    try {
                        sb.append(e.getKey()).append("=")
                                .append(java.net.URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                                .append("&");
                    } catch (Exception ignored) {
                    }
                });

        if (passphrase != null && !passphrase.isEmpty()) {
            sb.append("passphrase=")
                    .append(java.net.URLEncoder.encode(passphrase, StandardCharsets.UTF_8));
        } else {
            sb.setLength(sb.length() - 1); // remove trailing &
        }

        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] hash = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) {
            hex.append(String.format("%02x", b));
        }

        return hex.toString().equals(params.get("signature"));
    }
}
