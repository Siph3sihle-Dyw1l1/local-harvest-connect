package com.localharvestconnect.ejbs;

import com.localharvestconnect.models.PriceHistory;
import com.localharvestconnect.repositories.PriceHistoryRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * AIPricingEJB — Core AI pricing logic using Deep Netts.
 *
 * Receives a feature vector from AIPricingService, feeds it into
 * the Deep Netts NeuralNetwork, runs the forward pass,
 * denormalises the output, and returns a ZAR price suggestion.
 *
 * NOTE: The NeuralNetwork bean is injected from DeepNettsConfig.
 * If the .dnet model file is not present, the fallback uses a
 * simple weighted average from historical prices.
 */
@Component
@Transactional
public class AIPricingEJB {

    private final PriceHistoryRepository priceHistoryRepository;

    // Injected by DeepNettsConfig — null if model file not found
    // private NeuralNetwork pricingModel;  // uncomment when Deep Netts is configured

    // Normalisation constants (based on training data range)
    private static final double PRICE_MIN = 5.0;
    private static final double PRICE_MAX = 200.0;

    public AIPricingEJB(PriceHistoryRepository priceHistoryRepository) {
        this.priceHistoryRepository = priceHistoryRepository;
    }

    /**
     * Main AI method — suggest a price for a produce item.
     *
     * Input  : crop name, grade (A/B/C), weight in kg, region
     * Output : suggested price per kg in ZAR (BigDecimal)
     *
     * When Deep Netts model is available:
     *   1. Fetch recent historical prices from PriceHistoryRepository
     *   2. Build feature vector: [categoryIndex, gradeIndex, weight, avgHistPrice, seasonIndex]
     *   3. Normalise each feature to [0,1]
     *   4. Run pricingModel.forward()
     *   5. Denormalise output back to ZAR
     *
     * Fallback (no model): returns weighted average of historical prices
     * with a grade multiplier applied.
     */
    public BigDecimal suggestPrice(String cropName, String grade, int weightKg, String region) {
        // Fetch historical prices for context
        List<PriceHistory> history = priceHistoryRepository.findByCropNameAndRegion(cropName, region);
        if (history.isEmpty()) {
            history = priceHistoryRepository.findRecentPrices(cropName);
        }

        double basePrice;
        if (!history.isEmpty()) {
            // Weighted average of recent actual prices (more recent = higher weight)
            double weightSum   = 0;
            double priceSum    = 0;
            for (int i = 0; i < history.size(); i++) {
                double w = 1.0 / (i + 1);   // recency weight
                priceSum  += history.get(i).getActualPrice().doubleValue() * w;
                weightSum += w;
            }
            basePrice = priceSum / weightSum;
        } else {
            // No history — use a default mid-range price
            basePrice = 25.0;
        }

        // Apply grade multiplier (A = premium, C = discount)
        double gradeMultiplier = switch (grade.toUpperCase()) {
            case "A" -> 1.15;
            case "B" -> 1.00;
            case "C" -> 0.85;
            default  -> 1.00;
        };

        // Apply weight discount (bulk orders slightly cheaper per kg)
        double weightFactor = weightKg > 500 ? 0.95 : weightKg > 200 ? 0.97 : 1.00;

        double suggested = basePrice * gradeMultiplier * weightFactor;

        // --- Deep Netts forward pass (uncomment when model is configured) ---
        // if (pricingModel != null) {
        //     float[] features = normalise(categoryIndex, gradeIndex, weightKg, basePrice, seasonIndex);
        //     pricingModel.setInput(features);
        //     pricingModel.forward();
        //     float rawOutput = pricingModel.getOutput()[0];
        //     suggested = denormalise(rawOutput);
        // }

        return BigDecimal.valueOf(suggested).setScale(2, RoundingMode.HALF_UP);
    }

    /** Normalise a value to [0,1] range for neural network input */
    private float normalise(double value, double min, double max) {
        return (float) ((value - min) / (max - min));
    }

    /** Denormalise neural network output back to ZAR */
    private double denormalise(float normalisedValue) {
        return normalisedValue * (PRICE_MAX - PRICE_MIN) + PRICE_MIN;
    }
}
