package com.localharvestconnect.models;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Represents a procurement order placed by a Buyer. Maps to the 'orders' table.
 */
@Entity
@Table(name = "orders")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "produce"})
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produce_id", nullable = false)
    private Produce produce;

    private Integer quantityRequested;

    @Column(precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    private LocalDateTime orderDate = LocalDateTime.now();
    private LocalDateTime responseDate;

    public enum OrderStatus {
        PENDING, APPROVED, REJECTED, FULFILLED
    }
    @Column(name = "rejection_reason")
    private String rejectionReason;

    // ── Constructors ──────────────────────────────────────────────────────────
    public Order() {
    }

    public Order(User buyer, Produce produce, Integer qty, BigDecimal total) {
        this.buyer = buyer;
        this.produce = produce;
        this.quantityRequested = qty;
        this.totalPrice = total;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────
    public Long getId() {
        return id;
    }

    public User getBuyer() {
        return buyer;
    }

    public void setBuyer(User v) {
        this.buyer = v;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public Produce getProduce() {
        return produce;
    }

    public void setProduce(Produce v) {
        this.produce = v;
    }

    public Integer getQuantityRequested() {
        return quantityRequested;
    }

    public void setQuantityRequested(Integer v) {
        this.quantityRequested = v;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal v) {
        this.totalPrice = v;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus v) {
        this.status = v;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public LocalDateTime getResponseDate() {
        return responseDate;
    }

    public void setResponseDate(LocalDateTime v) {
        this.responseDate = v;
    }
}
