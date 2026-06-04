package com.localharvestconnect.controllers;

import com.localharvestconnect.services.AIPricingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIPricingController {

    private final AIPricingService aiPricingService;

    public AIPricingController(AIPricingService aiPricingService) {
        this.aiPricingService = aiPricingService;
    }

    /*
     * @param cropName
     * @param grade
     * @param weightKg
     * @param region
     * @return
     */
    @PostMapping("/price")
    public ResponseEntity<Map<String, BigDecimal>> suggestPrice(
            @RequestParam String cropName,
            @RequestParam(defaultValue = "B") String grade,
            @RequestParam(defaultValue = "100") int weightKg,
            @RequestParam(required = false, defaultValue = "") String region) {
        try {
            BigDecimal price = aiPricingService.getSuggestedPrice(cropName, grade, weightKg, region);
            return ResponseEntity.ok(Map.of("suggestedPrice", price));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
