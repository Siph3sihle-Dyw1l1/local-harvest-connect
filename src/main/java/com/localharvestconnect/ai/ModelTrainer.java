package com.localharvestconnect.ai;

public class ModelTrainer {

    // Network architecture
    private static final int INPUT_SIZE = 5;
    private static final int HIDDEN_SIZE = 8;
    private static final int OUTPUT_SIZE = 1;

    // Training hyperparameters
    private static final int EPOCHS = 500;
    private static final double LEARNING_RATE = 0.01;

    // Normalisation constants
    private static final double PRICE_MIN = 5.0;
    private static final double PRICE_MAX = 200.0;
    private static final double WEIGHT_MIN = 0.0;
    private static final double WEIGHT_MAX = 1000.0;

    public static void main(String[] args) {
        System.out.println("=== Local Harvest Connect — AI Pricing Model Trainer ===");
        System.out.println("This trainer requires a database connection and price history data.");
        System.out.println();
        System.out.println("Steps to train the model:");
        System.out.println("  1. Ensure the Spring Boot app has run at least once (populates PriceHistory)");
        System.out.println("  2. Uncomment the Deep Netts training code below");
        System.out.println("  3. Run: mvn exec:java -Dexec.mainClass=com.localharvestconnect.ai.ModelTrainer");
        System.out.println("  4. The trained model will be saved to:");
        System.out.println("     src/main/resources/models/pricing_model.dnet");
        System.out.println();
        System.out.println("Until then, AIPricingEJB uses the weighted-average fallback.");

    }

    /**
     * Normalise a value to [0,1] for neural network input
     *
     * @param value
     * @param min
     * @param max
     * @return
     */
    public static float normalise(double value, double min, double max) {
        return (float) ((value - min) / (max - min));
    }

    public static double denormalise(float normValue) {
        return normValue * (PRICE_MAX - PRICE_MIN) + PRICE_MIN;
    }

    /**
     * Map crop category string to a numeric index
     *
     * @param category
     * @return
     */
    public static float categoryIndex(String category) {
        return switch (category == null ? "" : category.toUpperCase()) {
            case "VEGETABLE" ->
                0.0f;
            case "FRUIT" ->
                0.33f;
            case "GRAIN" ->
                0.66f;
            case "LEAFY_GREEN" ->
                1.0f;
            default ->
                0.0f;
        };
    }

    /**
     * Map grade to a numeric index
     *
     * @param grade
     * @return
     */
    public static float gradeIndex(String grade) {
        return switch (grade == null ? "B" : grade.toUpperCase()) {
            case "A" ->
                1.0f;
            case "B" ->
                0.5f;
            case "C" ->
                0.0f;
            default ->
                0.5f;
        };
    }
}
