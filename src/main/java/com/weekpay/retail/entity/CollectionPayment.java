package com.weekpay.retail.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "collections")
public class CollectionPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private CreditSale sale;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amountPaid;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal balanceAfter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMode paymentMode;

    private String note;
    private LocalDateTime collectedAt = LocalDateTime.now();

    @Column(nullable = false)
    private boolean reversed = false;

    protected CollectionPayment() {}

    public CollectionPayment(CreditSale sale, BigDecimal amountPaid, BigDecimal balanceAfter, PaymentMode paymentMode, String note) {
        this.sale = sale;
        this.amountPaid = amountPaid;
        this.balanceAfter = balanceAfter;
        this.paymentMode = paymentMode;
        this.note = note;
    }

    public Long getId() { return id; }
    public CreditSale getSale() { return sale; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public PaymentMode getPaymentMode() { return paymentMode; }
    public String getNote() { return note; }
    public LocalDateTime getCollectedAt() { return collectedAt; }
    public boolean isReversed() { return reversed; }
    public void setReversed(boolean reversed) { this.reversed = reversed; }
}