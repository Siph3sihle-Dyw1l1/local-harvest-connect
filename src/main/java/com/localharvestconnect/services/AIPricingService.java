package com.localharvestconnect.services;

import com.localharvestconnect.ejbs.AIPricingEJB;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * AIPricingService — Coordinates between AIPricingController and AIPricingEJB.
 * Validates input, prepares features, and formats the result for the JSP view.
 */
@Service
public class AIPricingService {

    private final AIPricingEJB aiPricingEJB;

    public AIPricingService(AIPricingEJB aiPricingEJB) {
        this.aiPricingEJB = aiPricingEJB;
    }

    /**
     * Get AI price suggestion — called from the farmer listing form via
     * AJAX.Returns suggested price per kg in ZAR.
     *
     * @param cropName
     * @param grade
     * @param weightKg
     * @param region
     * @return
     */
    public BigDecimal getSuggestedPrice(String cropName, String grade, int weightKg, String region) {
        if (cropName == null || cropName.isBlank()) {
            throw new IllegalArgumentException("Crop name is required.");
        }
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Weight must be greater than 0.");
        }
        return aiPricingEJB.suggestPrice(cropName, grade != null ? grade : "B", weightKg, region != null ? region : "");
    }
}
