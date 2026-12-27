package com.weekpay.retail.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 15)
    private String phone;

    @Column(nullable = false, length = 100)
    private String areaRoute;

    private String address;

    @Column(nullable = false, length = 15)
    private String collectionDay;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAreaRoute() { return areaRoute; }
    public void setAreaRoute(String areaRoute) { this.areaRoute = areaRoute; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCollectionDay() { return collectionDay; }
    public void setCollectionDay(String collectionDay) { this.collectionDay = collectionDay; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}