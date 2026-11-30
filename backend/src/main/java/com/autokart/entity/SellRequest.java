package com.autokart.entity;

import com.autokart.enums.SellRequestStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sell_requests")
public class SellRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(nullable = false, length = 100)
    private String customerName;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(nullable = false, length = 150)
    private String carName;

    @Column(name = "model_year", nullable = false)
    private Integer year;

    @Column(nullable = false)
    private Integer km;

    @Column(nullable = false, length = 30)
    private String owners;

    @Column(name = "car_condition", nullable = false, length = 40)
    private String condition;

    @Column(nullable = false, length = 40)
    private String transmission;

    @Column(nullable = false, length = 40)
    private String fuelType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal expectedPrice;

    @Column(nullable = false, length = 150)
    private String location;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(columnDefinition = "LONGTEXT")
    private String image;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SellRequestStatus status = SellRequestStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime submittedOn;

    protected SellRequest() {
    }

    public SellRequest(User seller, String carName, Integer year, Integer km, String owners,
                       String condition, String transmission, String fuelType,
                       BigDecimal expectedPrice, String location, String description, String image) {
        this.seller = seller;
        this.customerName = seller.getName();
        this.email = seller.getEmail();
        this.phone = seller.getPno();
        this.carName = carName;
        this.year = year;
        this.km = km;
        this.owners = owners;
        this.condition = condition;
        this.transmission = transmission;
        this.fuelType = fuelType;
        this.expectedPrice = expectedPrice;
        this.location = location;
        this.description = description;
        this.image = image;
        this.status = SellRequestStatus.PENDING;
        this.submittedOn = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getSeller() {
        return seller;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getCarName() {
        return carName;
    }

    public Integer getYear() {
        return year;
    }

    public Integer getKm() {
        return km;
    }

    public String getOwners() {
        return owners;
    }

    public String getCondition() {
        return condition;
    }

    public String getTransmission() {
        return transmission;
    }

    public String getFuelType() {
        return fuelType;
    }

    public BigDecimal getExpectedPrice() {
        return expectedPrice;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public String getImage() {
        return image;
    }

    public SellRequestStatus getStatus() {
        return status;
    }

    public void setStatus(SellRequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getSubmittedOn() {
        return submittedOn;
    }
}
