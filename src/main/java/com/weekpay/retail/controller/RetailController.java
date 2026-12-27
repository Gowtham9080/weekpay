package com.weekpay.retail.controller;

import com.weekpay.retail.dto.*;
import com.weekpay.retail.entity.*;
import com.weekpay.retail.service.RetailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
@Tag(name = "WeekPay Retail API")
public class RetailController {

    private final RetailService service;

    public RetailController(RetailService service) {
        this.service = service;
    }

    @Operation(summary = "Public shop info for storefront & login")
    @GetMapping("/public/shop")
    public ShopSettings publicShop() { return service.getSettings(); }

    @Operation(summary = "Update shop name, WhatsApp number & address (Admin)")
    @PutMapping("/settings")
    public ShopSettings updateSettings(@Valid @RequestBody SettingsRequest r) { return service.updateSettings(r); }

    @Operation(summary = "Change owner password (Admin)")
    @PostMapping("/settings/password")
    public Map<String, String> changePassword(Authentication auth, @Valid @RequestBody PasswordChangeRequest r) {
        service.changePassword(auth.getName(), r);
        return Map.of("status", "Password updated");
    }

    @Operation(summary = "Register a new customer")
    @PostMapping("/customers") @ResponseStatus(HttpStatus.CREATED)
    public Customer createCustomer(@Valid @RequestBody CustomerRequest r) { return service.createCustomer(r); }

    @Operation(summary = "List customers")
    @GetMapping("/customers")
    public List<Customer> customers(@RequestParam(required = false) String area) { return service.listCustomers(area); }

    @Operation(summary = "Add a product to catalog (Admin)")
    @PostMapping("/products") @ResponseStatus(HttpStatus.CREATED)
    public Product createProduct(@Valid @RequestBody ProductRequest r) { return service.createProduct(r); }

    @Operation(summary = "List all products (Public)")
    @GetMapping("/products")
    public List<Product> products() { return service.listProducts(); }

    @Operation(summary = "Delete a product (Admin)")
    @DeleteMapping("/products/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) { service.deleteProduct(id); }

    @Operation(summary = "Create credit sale")
    @PostMapping("/sales") @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createSale(@Valid @RequestBody SaleRequest r) { return service.createSale(r); }

    @Operation(summary = "Get active due list for weekly collection")
    @GetMapping("/collections/due")
    public List<Map<String, Object>> dueList(@RequestParam(required = false) String area) { return service.dueList(area); }

    @Operation(summary = "Record weekly collection payment")
    @PostMapping("/collections")
    public Map<String, Object> collect(@Valid @RequestBody CollectRequest r) { return service.collectPayment(r); }

    @Operation(summary = "Reverse a mistaken payment entry")
    @PostMapping("/collections/{paymentId}/reverse")
    public Map<String, Object> reverse(@PathVariable Long paymentId) { return service.reversePayment(paymentId); }

    @Operation(summary = "Get payment history for a credit sale")
    @GetMapping("/sales/{saleId}/history")
    public List<CollectionPayment> history(@PathVariable Long saleId) { return service.saleHistory(saleId); }

    @Operation(summary = "Get admin dashboard totals + today's Cash/UPI")
    @GetMapping("/dashboard/summary")
    public Map<String, Object> summary() { return service.summary(); }
}