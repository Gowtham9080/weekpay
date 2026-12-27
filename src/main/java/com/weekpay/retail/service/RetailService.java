package com.weekpay.retail.service;

import com.weekpay.retail.dto.*;
import com.weekpay.retail.entity.*;
import com.weekpay.retail.exception.ApiException;
import com.weekpay.retail.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Service
public class RetailService {

    private final CustomerRepository customers;
    private final CreditSaleRepository sales;
    private final CollectionPaymentRepository payments;
    private final ProductRepository products;
    private final ShopSettingsRepository settings;
    private final UserDetailsManager users;
    private final PasswordEncoder encoder;

    public RetailService(CustomerRepository customers, CreditSaleRepository sales,
                         CollectionPaymentRepository payments, ProductRepository products,
                         ShopSettingsRepository settings, UserDetailsManager users, PasswordEncoder encoder) {
        this.customers = customers;
        this.sales = sales;
        this.payments = payments;
        this.products = products;
        this.settings = settings;
        this.users = users;
        this.encoder = encoder;
    }

    public ShopSettings getSettings() {
        return settings.findById(1L).orElseGet(() -> {
            ShopSettings s = new ShopSettings();
            s.setShopName("WeekPay Retail");
            s.setTagline("Home Appliances, Utensils, Mattress, Steel Furniture & Inners");
            s.setWhatsappPhone("9876543210");
            s.setAddress("Tamil Nadu");
            return settings.save(s);
        });
    }

    public ShopSettings updateSettings(SettingsRequest r) {
        ShopSettings s = getSettings();
        s.setShopName(r.shopName());
        s.setTagline(r.tagline());
        s.setWhatsappPhone(r.whatsappPhone());
        s.setAddress(r.address());
        return settings.save(s);
    }

    public void changePassword(String username, PasswordChangeRequest r) {
        UserDetails u = users.loadUserByUsername(username);
        if (!encoder.matches(r.currentPassword(), u.getPassword())) {
            throw new ApiException("Current password is incorrect", HttpStatus.BAD_REQUEST);
        }
        users.updateUser(User.withUserDetails(u).password(encoder.encode(r.newPassword())).build());
    }

    public Customer createCustomer(CustomerRequest r) {
        if (customers.existsByPhone(r.phone())) {
            throw new ApiException("Phone number already registered", HttpStatus.CONFLICT);
        }
        Customer c = new Customer();
        c.setFullName(r.fullName());
        c.setPhone(r.phone());
        c.setAreaRoute(r.areaRoute());
        c.setAddress(r.address());
        c.setCollectionDay(r.collectionDay().toUpperCase());
        return customers.save(c);
    }

    public List<Customer> listCustomers(String area) {
        return (area == null || area.isBlank()) ? customers.findAll() : customers.findByAreaRouteIgnoreCase(area);
    }

    public Product createProduct(ProductRequest r) {
        if (r.downPayment().compareTo(r.sellingPrice()) >= 0) {
            throw new ApiException("Down payment must be less than selling price", HttpStatus.BAD_REQUEST);
        }
        Product p = new Product();
        p.setName(r.name());
        p.setCategory(r.category().toUpperCase());
        p.setSellingPrice(r.sellingPrice());
        p.setDownPayment(r.downPayment());
        p.setWeeklyEmi(r.weeklyEmi());
        p.setStockQty(r.stockQty());
        p.setImageUrl(r.imageUrl());
        return products.save(p);
    }

    public List<Product> listProducts() {
        return products.findAllByOrderByIdDesc();
    }

    public void deleteProduct(Long id) {
        products.deleteById(id);
    }

    @Transactional
    public Map<String, Object> createSale(SaleRequest r) {
        if (r.downPayment().compareTo(r.totalAmount()) >= 0) {
            throw new ApiException("Down payment must be less than total amount", HttpStatus.BAD_REQUEST);
        }
        Customer c = customers.findById(r.customerId())
                .orElseThrow(() -> new ApiException("Customer not found", HttpStatus.NOT_FOUND));
        BigDecimal balance = r.totalAmount().subtract(r.downPayment());

        CreditSale s = new CreditSale();
        s.setCustomer(c);
        s.setItemSummary(r.itemSummary());
        s.setTotalAmount(r.totalAmount());
        s.setDownPayment(r.downPayment());
        s.setBalanceDue(balance);
        s.setWeeklyTarget(r.weeklyTarget());
        s.setImageUrl(r.imageUrl());
        CreditSale saved = sales.save(s);

        Map<String, Object> res = new HashMap<>();
        res.put("saleId", saved.getId());
        res.put("customerName", c.getFullName());
        res.put("phone", c.getPhone());
        res.put("itemSummary", saved.getItemSummary());
        res.put("totalAmount", saved.getTotalAmount());
        res.put("downPayment", saved.getDownPayment());
        res.put("balanceDue", saved.getBalanceDue());
        res.put("weeklyTarget", saved.getWeeklyTarget());
        res.put("nextDueDate", saved.getNextDueDate());
        res.put("imageUrl", saved.getImageUrl() == null ? "" : saved.getImageUrl());
        return res;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> dueList(String area) {
        List<CreditSale> list = (area == null || area.isBlank())
                ? sales.findByStatus(SaleStatus.ACTIVE)
                : sales.findByStatusAndCustomer_AreaRouteIgnoreCase(SaleStatus.ACTIVE, area);

        return list.stream().map(s -> {
            Map<String, Object> m = new HashMap<>();
            m.put("saleId", s.getId());
            m.put("customerName", s.getCustomer().getFullName());
            m.put("phone", s.getCustomer().getPhone());
            m.put("areaRoute", s.getCustomer().getAreaRoute());
            m.put("collectionDay", s.getCustomer().getCollectionDay());
            m.put("itemSummary", s.getItemSummary());
            m.put("totalAmount", s.getTotalAmount());
            m.put("downPayment", s.getDownPayment());
            m.put("balanceDue", s.getBalanceDue());
            m.put("weeklyTarget", s.getWeeklyTarget());
            m.put("nextDueDate", s.getNextDueDate());
            m.put("imageUrl", s.getImageUrl() == null ? "" : s.getImageUrl());
            return m;
        }).toList();
    }

    @Transactional
    public Map<String, Object> collectPayment(CollectRequest r) {
        CreditSale s = sales.findById(r.saleId())
                .orElseThrow(() -> new ApiException("Sale not found", HttpStatus.NOT_FOUND));
        if (s.getStatus() == SaleStatus.PAID) {
            throw new ApiException("This bill is already fully paid", HttpStatus.BAD_REQUEST);
        }
        if (r.paymentMode() != PaymentMode.SKIPPED && r.amountPaid().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException("Amount must be greater than 0", HttpStatus.BAD_REQUEST);
        }
        if (r.amountPaid().compareTo(s.getBalanceDue()) > 0) {
            throw new ApiException("Amount exceeds remaining balance", HttpStatus.BAD_REQUEST);
        }

        BigDecimal newBalance = s.getBalanceDue().subtract(r.amountPaid());
        s.setBalanceDue(newBalance);
        s.setNextDueDate(s.getNextDueDate().plusWeeks(1));
        if (newBalance.compareTo(BigDecimal.ZERO) == 0) {
            s.setStatus(SaleStatus.PAID);
        }
        sales.save(s);

        CollectionPayment p = payments.save(new CollectionPayment(s, r.amountPaid(), newBalance, r.paymentMode(), r.note()));
        Map<String, Object> res = new HashMap<>();
        res.put("paymentId", p.getId());
        res.put("saleId", s.getId());
        res.put("customerName", s.getCustomer().getFullName());
        res.put("phone", s.getCustomer().getPhone());
        res.put("itemSummary", s.getItemSummary());
        res.put("totalAmount", s.getTotalAmount());
        res.put("amountPaid", p.getAmountPaid());
        res.put("paymentMode", p.getPaymentMode());
        res.put("balanceAfter", newBalance);
        res.put("status", s.getStatus());
        res.put("nextDueDate", s.getNextDueDate());
        return res;
    }

    @Transactional
    public Map<String, Object> reversePayment(Long paymentId) {
        CollectionPayment p = payments.findById(paymentId)
                .orElseThrow(() -> new ApiException("Payment not found", HttpStatus.NOT_FOUND));
        if (p.isReversed()) {
            throw new ApiException("Payment is already reversed", HttpStatus.BAD_REQUEST);
        }
        p.setReversed(true);
        payments.save(p);

        CreditSale s = p.getSale();
        s.setBalanceDue(s.getBalanceDue().add(p.getAmountPaid()));
        s.setStatus(SaleStatus.ACTIVE);
        sales.save(s);

        return Map.of("paymentId", p.getId(), "saleId", s.getId(), "restoredBalance", s.getBalanceDue());
    }

    @Transactional(readOnly = true)
    public List<CollectionPayment> saleHistory(Long saleId) {
        return payments.findBySale_IdOrderByCollectedAtDesc(saleId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> summary() {
        List<CreditSale> active = sales.findByStatus(SaleStatus.ACTIVE);
        BigDecimal totalOutstanding = active.stream().map(CreditSale::getBalanceDue).reduce(BigDecimal.ZERO, BigDecimal::add);

        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().plusDays(1).atStartOfDay();
        List<CollectionPayment> todayList = payments.findByCollectedAtGreaterThanEqualAndCollectedAtLessThanAndReversedFalse(start, end);

        BigDecimal todayCash = todayList.stream().filter(p -> p.getPaymentMode() == PaymentMode.CASH)
                .map(CollectionPayment::getAmountPaid).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal todayUpi = todayList.stream().filter(p -> p.getPaymentMode() == PaymentMode.UPI)
                .map(CollectionPayment::getAmountPaid).reduce(BigDecimal.ZERO, BigDecimal::add);

        return Map.of("totalCustomers", customers.count(), "activeBills", active.size(),
                "totalOutstanding", totalOutstanding, "totalProducts", products.count(),
                "todayCash", todayCash, "todayUpi", todayUpi, "todayTotal", todayCash.add(todayUpi));
    }
}