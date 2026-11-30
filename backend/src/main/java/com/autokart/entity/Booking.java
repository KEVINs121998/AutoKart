package com.autokart.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "bookings", uniqueConstraints = @UniqueConstraint(columnNames = "car_id"))
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @Column(nullable = false)
    private LocalDate bookingDate;

    @Column(nullable = false)
    private LocalDate createdAt;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    protected Booking() {
    }

    public Booking(User user, Car car, LocalDate bookingDate, LocalDate createdAt,
                   BigDecimal amount) {
        this.user = user;
        this.car = car;
        this.bookingDate = bookingDate;
        this.createdAt = createdAt;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Car getCar() {
        return car;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
