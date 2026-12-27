package com.weekpay.retail.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.weekpay.retail.repository.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BackupService {

    private final CustomerRepository customers;
    private final CreditSaleRepository sales;
    private final ProductRepository products;
    private final CollectionPaymentRepository payments;
    private final ObjectMapper mapper;
    private final Path backupDir;

    public BackupService(CustomerRepository customers, CreditSaleRepository sales,
                         ProductRepository products, CollectionPaymentRepository payments,
                         ObjectMapper mapper, @Value("${user.home}/weekpay-backups") String dir) throws Exception {
        this.customers = customers;
        this.sales = sales;
        this.products = products;
        this.payments = payments;
        this.mapper = mapper;
        this.backupDir = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(this.backupDir);
    }

    @Transactional(readOnly = true)
    @Scheduled(cron = "0 0 23 * * *")
    public void autoNightlyBackup() throws Exception {
        List<Map<String, Object>> saleRows = sales.findAll().stream().map(s -> Map.<String, Object>of(
                "id", s.getId(),
                "customerId", s.getCustomer().getId(),
                "itemSummary", s.getItemSummary(),
                "totalAmount", s.getTotalAmount(),
                "downPayment", s.getDownPayment(),
                "balanceDue", s.getBalanceDue(),
                "status", s.getStatus().name()
        )).toList();

        Map<String, Object> snapshot = Map.of(
                "date", LocalDate.now().toString(),
                "customers", customers.findAll(),
                "products", products.findAll(),
                "sales", saleRows,
                "collections", payments.findAll()
        );
        Path target = backupDir.resolve("backup_" + LocalDate.now() + ".json");
        mapper.writerWithDefaultPrettyPrinter().writeValue(target.toFile(), snapshot);
    }
}