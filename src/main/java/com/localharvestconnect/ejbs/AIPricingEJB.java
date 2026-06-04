package com.localharvestconnect.ejbs;

import com.localharvestconnect.models.PriceHistory;
import com.localharvestconnect.repositories.PriceHistoryRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
@Transactional
public class AIPricingEJB {

    private final PriceHistoryRepository priceHistoryRepository;

    private static final double PRICE_MIN = 5.0;
    private static final double PRICE_MAX = 200.0;

    public AIPricingEJB(PriceHistoryRepository priceHistoryRepository) {
        this.priceHistoryRepository = priceHistoryRepository;
    }

    public BigDecimal suggestPrice(String cropName, String grade, int weightKg, String region) {
        // Fetch historical prices for context
        List<PriceHistory> history = priceHistoryRepository.findByCropNameAndRegion(cropName, region);
        if (history.isEmpty()) {
            history = priceHistoryRepository.findRecentPrices(cropName);
        }

        double basePrice;
        if (!history.isEmpty()) {
            // Weighted average of recent actual prices (more recent = higher weight)
            double weightSum = 0;
            double priceSum = 0;
            for (int i = 0; i < history.size(); i++) {
                double w = 1.0 / (i + 1);
                priceSum += history.get(i).getActualPrice().doubleValue() * w;
                weightSum += w;
            }
            basePrice = priceSum / weightSum;
        } else {
            // No history — use a default mid-range price
            basePrice = 25.0;
        }

        // Apply grade multiplier (A = premium, C = discount)
        double gradeMultiplier = switch (grade.toUpperCase()) {
            case "A" ->
                1.15;
            case "B" ->
                1.00;
            case "C" ->
                0.85;
            default ->
                1.00;
        };

        // Apply weight discount (bulk orders slightly cheaper per kg)
        double weightFactor = weightKg > 500 ? 0.95 : weightKg > 200 ? 0.97 : 1.00;

        double suggested = basePrice * gradeMultiplier * weightFactor;

        return BigDecimal.valueOf(suggested).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Normalise a value to [0,1] range for neural network input
     */
    private float normalise(double value, double min, double max) {
        return (float) ((value - min) / (max - min));
    }

    /**
     * Denormalise neural network output back to ZAR
     */
    private double denormalise(float normalisedValue) {
        return normalisedValue * (PRICE_MAX - PRICE_MIN) + PRICE_MIN;
    }
}
