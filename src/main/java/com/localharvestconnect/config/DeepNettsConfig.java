package com.localharvestconnect.config;

import org.springframework.context.annotation.Configuration;

/**
 * DeepNettsConfig — Loads the Deep Netts neural network model at startup.
 *
 * The model file (pricing_model.dnet) must be placed in:
 * src/main/resources/models/pricing_model.dnet
 *
 * To enable: add the Deep Netts dependency to pom.xml and uncomment
 * the NeuralNetwork bean below. The AIPricingEJB will then inject it.
 *
 * Deep Netts Maven dependency (already in pom.xml):
 *   <groupId>com.deepnetts</groupId>
 *   <artifactId>deepnetts-core</artifactId>
 *   <version>1.13</version>
 */
@Configuration
public class DeepNettsConfig {

    // Uncomment when Deep Netts model file is ready:
    //
    // @Bean
    // public NeuralNetwork pricingModel() throws Exception {
    //     Resource modelResource = new ClassPathResource("models/pricing_model.dnet");
    //     return NeuralNetwork.load(modelResource.getInputStream());
    // }

    /**
     * Placeholder — model initialisation happens here.
     * The AIPricingEJB uses a weighted-average fallback
     * until the .dnet model file is trained and placed here.
     */
}
