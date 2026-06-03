package com.localharvestconnect.controllers;

import com.localharvestconnect.models.Produce;
import com.localharvestconnect.services.ProduceService;
import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final ProduceService produceService;

    public PaymentController(ProduceService produceService) {
        this.produceService = produceService;
        // This is a standard Stripe test key. Replace with your own key from the Stripe Dashboard later.
        Stripe.apiKey = "sk_test_51P7xK1RuVExY8mZ0V8K5N3m9X2z1V5b9C7xK2m5N8V3b1C7xK2m5N8V3b1C7xK2m5N8V3b1C";
    }

    @PostMapping("/create-checkout-session")
    public ResponseEntity<String> createCheckoutSession(@RequestBody List<Map<String, Object>> cartItems) {
        try {
            SessionCreateParams.Builder paramsBuilder = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    // Where to send the user after they finish paying securely
                    .setSuccessUrl("https://local-harvest-connect.onrender.com/marketplace?success=true")
                    .setCancelUrl("https://local-harvest-connect.onrender.com/marketplace?cancel=true");

            // Loop through each item sent by the localCart frontend array
            for (Map<String, Object> item : cartItems) {
                Long produceId = Long.valueOf(item.get("produceId").toString());
                Integer qty = Integer.valueOf(item.get("qty").toString());

                // Secure database verification: Never trust prices sent directly from the frontend UI
                Produce produce = produceService.findById(produceId);

                // Stripe processes values in cents (e.g., R14.00 must be passed as 1400)
                long amountInCents = produce.getPricePerKg().multiply(BigDecimal.valueOf(100)).longValue();

                paramsBuilder.addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(Long.valueOf(qty))
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("zar")
                                                .setUnitAmount(amountInCents)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName(produce.getCropName())
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                );
            }

            // Request the session URL from Stripe's API cloud
            Session session = Session.create(paramsBuilder.build());

            // Return the secure URL back to your JavaScript window.location.href line
            return ResponseEntity.ok(session.getUrl());

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Payment Initialization Error: " + e.getMessage());
        }
    }
}
