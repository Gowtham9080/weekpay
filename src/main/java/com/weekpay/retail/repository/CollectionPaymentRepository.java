package com.weekpay.retail.repository;

import com.weekpay.retail.entity.CollectionPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface CollectionPaymentRepository extends JpaRepository<CollectionPayment, Long> {
    List<CollectionPayment> findBySale_IdOrderByCollectedAtDesc(Long saleId);
    List<CollectionPayment> findByCollectedAtGreaterThanEqualAndCollectedAtLessThanAndReversedFalse(LocalDateTime start, LocalDateTime end);
}