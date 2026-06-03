package com.localharvestconnect.controllers;

import com.stripe.model.Event;
import com.stripe.net.Webhook;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    private final String endpointSecret = "whsec_your_webhook_secret";

    @PostMapping("/stripe")
    public ResponseEntity<String> handleStripeEvent(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {

        try {
            // Verify the event came from Stripe, not a malicious user
            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);

            // Handle the specific event type
            if ("checkout.session.completed".equals(event.getType())) {
                // The payment was successful!
                // TODO: Find the order in your database and mark it as "PAID"
                System.out.println("Payment succeeded!");
            }

            return ResponseEntity.ok().build();

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Webhook verification failed.");
        }
    }
}
