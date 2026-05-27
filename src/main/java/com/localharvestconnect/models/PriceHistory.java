package com.localharvestconnect.models;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Stores historical AI-suggested and actual prices per crop. Used by Deep Netts
 * to improve future suggestions. Maps to the 'price_history' table.
 */
@Entity
@Table(name = "price_history")
public class PriceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String cropName;

    @Column(precision = 10, scale = 2)
    private BigDecimal suggestedPrice;

    @Column(precision = 10, scale = 2)
    private BigDecimal actualPrice;

    private String region;
    private String category;
    private LocalDateTime recordedDate = LocalDateTime.now();

    // ── Constructors ──────────────────────────────────────────────────────────
    public PriceHistory() {
    }

    public PriceHistory(String cropName, BigDecimal suggested, BigDecimal actual, String region) {
        this.cropName = cropName;
        this.suggestedPrice = suggested;
        this.actualPrice = actual;
        this.region = region;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────
    public Long getId() {
        return id;
    }

    public String getCropName() {
        return cropName;
    }

    public void setCropName(String v) {
        this.cropName = v;
    }

    public BigDecimal getSuggestedPrice() {
        return suggestedPrice;
    }

    public void setSuggestedPrice(BigDecimal v) {
        this.suggestedPrice = v;
    }

    public BigDecimal getActualPrice() {
        return actualPrice;
    }

    public void setActualPrice(BigDecimal v) {
        this.actualPrice = v;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String v) {
        this.region = v;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String v) {
        this.category = v;
    }

    public LocalDateTime getRecordedDate() {
        return recordedDate;
    }
}
