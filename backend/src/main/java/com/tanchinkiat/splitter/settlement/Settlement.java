package com.tanchinkiat.splitter.settlement;

import com.tanchinkiat.splitter.trip.Trip;
import com.tanchinkiat.splitter.user.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "settlements")
public class Settlement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "from_user_id")
    private User from;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "to_user_id")
    private User to;

    // In the trip's base currency
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Settlement() {
    }

    public Settlement(Trip trip, User from, User to, BigDecimal amount) {
        this.trip = trip;
        this.from = from;
        this.to = to;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public Trip getTrip() {
        return trip;
    }

    public User getFrom() {
        return from;
    }

    public User getTo() {
        return to;
    }

    public BigDecimal getAmount() { return amount; }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
