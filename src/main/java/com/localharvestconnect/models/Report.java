package com.localharvestconnect.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a generated report record stored for audit. Maps to the 'reports'
 * table.
 */
@Entity
@Table(name = "reports")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String reportType;   // MARKET_PRICING, PROCUREMENT_LOG, SUPPLY_SUMMARY

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generated_by")
    private User generatedBy;

    private LocalDateTime generatedDate = LocalDateTime.now();
    private String filePath;

    @Column(length = 2000)
    private String summary;

    // ── Constructors ──────────────────────────────────────────────────────────
    public Report() {
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────
    public Long getId() {
        return id;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String v) {
        this.reportType = v;
    }

    public User getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(User v) {
        this.generatedBy = v;
    }

    public LocalDateTime getGeneratedDate() {
        return generatedDate;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String v) {
        this.filePath = v;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String v) {
        this.summary = v;
    }
}
