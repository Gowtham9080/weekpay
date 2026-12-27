package com.weekpay.retail.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "shop_settings")
public class ShopSettings {
    @Id
    private Long id = 1L;
    @Column(nullable = false, length = 100)
    private String shopName;
    @Column(nullable = false, length = 200)
    private String tagline;
    @Column(nullable = false, length = 15)
    private String whatsappPhone;
    private String address;

    public Long getId() { return id; }
    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }
    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }
    public String getWhatsappPhone() { return whatsappPhone; }
    public void setWhatsappPhone(String whatsappPhone) { this.whatsappPhone = whatsappPhone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}