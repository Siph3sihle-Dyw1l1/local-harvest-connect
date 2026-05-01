package com.localharvestconnect.ai;

/**
 * ModelTrainer — Offline utility for training the Deep Netts pricing model.
 *
 * HOW TO USE:
 *   1. Run this class ONCE from the command line (not during normal app startup).
 *   2. It loads PriceHistory records, builds a training dataset,
 *      trains the feedforward neural network, and saves the model
 *      to src/main/resources/models/pricing_model.dnet
 *   3. The saved .dnet file is then picked up by DeepNettsConfig
 *      and injected into AIPricingEJB at runtime.
 *
 * TRAINING FEATURES (input vector per record):
 *   [0] categoryIndex   — 0=Vegetable, 1=Fruit, 2=Grain, 3=LeafyGreen
 *   [1] gradeIndex      — 0=C, 0.5=B, 1.0=A
 *   [2] weightNorm      — weight in kg normalised to [0,1] (range 0–1000)
 *   [3] avgHistPrice    — average historical price for that crop, normalised
 *   [4] seasonIndex     — 0=Summer, 0.33=Autumn, 0.66=Winter, 1=Spring
 *
 * OUTPUT:
 *   [0] normalisedPrice — suggested price per kg, normalised to [0,1]
 *                         (denormalise: value * (200 - 5) + 5 = ZAR price)
 *
 * Deep Netts dependency must be in pom.xml (already added):
 *   groupId: com.deepnetts
 *   artifactId: deepnetts-core
 *   version: 1.13
 *
 * NOTE: This file is a UTILITY — it is NOT loaded by Spring on startup.
 *       Run it manually once training data is available in the DB.
 */
public class ModelTrainer {

    // Network architecture
    private static final int INPUT_SIZE  = 5;
    private static final int HIDDEN_SIZE = 8;
    private static final int OUTPUT_SIZE = 1;

    // Training hyperparameters
    private static final int    EPOCHS        = 500;
    private static final double LEARNING_RATE = 0.01;

    // Normalisation constants
    private static final double PRICE_MIN  = 5.0;
    private static final double PRICE_MAX  = 200.0;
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

        /*
         * ── Uncomment to enable Deep Netts training ─────────────────────────
         *
         * // 1. Load training data from CSV or DB export
         * DataSet<BasicDataSetItem> dataSet = DataSet.builder()
         *     .fromCsv("price_history_export.csv")
         *     .withInputColumns(5)
         *     .withOutputColumns(1)
         *     .build();
         *
         * // 2. Build feedforward network
         * FeedForwardNetwork network = FeedForwardNetwork.builder()
         *     .addInputLayer(INPUT_SIZE)
         *     .addFullyConnectedLayer(HIDDEN_SIZE, ActivationFunctions.TANH)
         *     .addFullyConnectedLayer(4, ActivationFunctions.TANH)
         *     .addOutputLayer(OUTPUT_SIZE, ActivationFunctions.LINEAR)
         *     .withLossFunction(LossType.MEAN_SQUARED_ERROR)
         *     .withLearningRate(LEARNING_RATE)
         *     .build();
         *
         * // 3. Train
         * network.setTrainingData(dataSet);
         * for (int epoch = 0; epoch < EPOCHS; epoch++) {
         *     network.train();
         *     if (epoch % 50 == 0) {
         *         System.out.printf("Epoch %d — Loss: %.6f%n", epoch, network.getLoss());
         *     }
         * }
         *
         * // 4. Save model
         * network.saveModel("src/main/resources/models/pricing_model.dnet");
         * System.out.println("Model saved to pricing_model.dnet");
         *
         * ────────────────────────────────────────────────────────────────────
         */
    }

    /** Normalise a value to [0,1] for neural network input */
    public static float normalise(double value, double min, double max) {
        return (float) ((value - min) / (max - min));
    }

    /** Denormalise a [0,1] output back to a ZAR price */
    public static double denormalise(float normValue) {
        return normValue * (PRICE_MAX - PRICE_MIN) + PRICE_MIN;
    }

    /** Map crop category string to a numeric index */
    public static float categoryIndex(String category) {
        return switch (category == null ? "" : category.toUpperCase()) {
            case "VEGETABLE"   -> 0.0f;
            case "FRUIT"       -> 0.33f;
            case "GRAIN"       -> 0.66f;
            case "LEAFY_GREEN" -> 1.0f;
            default            -> 0.0f;
        };
    }

    /** Map grade to a numeric index */
    public static float gradeIndex(String grade) {
        return switch (grade == null ? "B" : grade.toUpperCase()) {
            case "A" -> 1.0f;
            case "B" -> 0.5f;
            case "C" -> 0.0f;
            default  -> 0.5f;
        };
    }
}
