package com.tanchinkiat.splitter.expense;

import com.tanchinkiat.splitter.trip.Trip;
import com.tanchinkiat.splitter.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "expenses")
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "paid_by_user_id")
    private User paidBy;

    @Column(nullable = false)
    private String description;

    // What was paid, in the currency it was paid in
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal originalAmount;

    @Column(nullable = false, length = 3)
    @JdbcTypeCode(SqlTypes.CHAR)
    private String currencyCode;

    // Locked when the expense is logged, so old balances don't move
    @Column(nullable = false, precision = 18, scale = 8)
    private BigDecimal exchangeRate;

    // The same amount in the trip's base currency
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal baseAmount;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @ElementCollection
    @CollectionTable(name = "expense_splits", joinColumns = @JoinColumn(name = "expense_id"))
    @MapKeyJoinColumn(name = "user_id")
    @Column(name = "share", nullable = false, precision = 12, scale = 2)
    private Map<User, BigDecimal> shares = new HashMap<>();

    protected Expense() {
    }

    public Expense(Trip trip, User paidBy, String description, BigDecimal originalAmount,
                   String currencyCode, BigDecimal exchangeRate, BigDecimal baseAmount) {
        this.trip = trip;
        this.paidBy = paidBy;
        this.description = description;
        this.originalAmount = originalAmount;
        this.currencyCode = currencyCode;
        this.exchangeRate = exchangeRate;
        this.baseAmount = baseAmount;
    }

    public Long getId() {
        return id;
    }

    public Trip getTrip() {
        return trip;
    }

    public User getPaidBy() {
        return paidBy;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public BigDecimal getBaseAmount() {
        return baseAmount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Map<User, BigDecimal> getShares() {
        return Map.copyOf(shares);
    }

    public void addShare(User user, BigDecimal share) {
        shares.put(user, share);
    }
}
