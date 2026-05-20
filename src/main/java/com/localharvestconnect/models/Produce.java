package com.localharvestconnect.models;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a produce listing created by a Farmer. Maps to the 'produce'
 * table.
 */
@Entity
@Table(name = "produce")
public class Produce {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    private User farmer;

    @Column(nullable = false)
    private String cropName;

    private String category;      // VEGETABLE, FRUIT, GRAIN, LEAFY_GREEN
    private String grade;         // A, B, C
    private Integer weightKg;
    private Integer quantityAvailable;

    @Column(precision = 10, scale = 2)
    private BigDecimal pricePerKg;

    @Column(precision = 10, scale = 2)
    private BigDecimal aiSuggestedPrice;

    private String photoUrl;
    private String location;

    @Column(nullable = false)
    private boolean isActive = true;
    @Column(nullable = false, updatable = false)
    private LocalDateTime listedDate = LocalDateTime.now();

    // ── Constructors ──────────────────────────────────────────────────────────
    public Produce() {
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────
    public Long getId() {
        return id;
    }

    public User getFarmer() {
        return farmer;
    }

    public void setFarmer(User v) {
        this.farmer = v;
    }

    public String getCropName() {
        return cropName;
    }

    public void setCropName(String v) {
        this.cropName = v;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String v) {
        this.category = v;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String v) {
        this.grade = v;
    }

    public Integer getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(Integer v) {
        this.weightKg = v;
    }

    public Integer getQuantityAvailable() {
        return quantityAvailable;
    }

    public void setQuantityAvailable(Integer v) {
        this.quantityAvailable = v;
    }

    public BigDecimal getPricePerKg() {
        return pricePerKg;
    }

    public void setPricePerKg(BigDecimal v) {
        this.pricePerKg = v;
    }

    public BigDecimal getAiSuggestedPrice() {
        return aiSuggestedPrice;
    }

    public void setAiSuggestedPrice(BigDecimal v) {
        this.aiSuggestedPrice = v;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String v) {
        this.photoUrl = v;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String v) {
        this.location = v;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean v) {
        this.isActive = v;
    }

    public LocalDateTime getListedDate() {
        return listedDate;
    }
}
