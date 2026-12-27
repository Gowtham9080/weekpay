package com.weekpay.retail.repository;

import com.weekpay.retail.entity.*;
import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface CreditSaleRepository extends JpaRepository<CreditSale, Long> {
    @EntityGraph(attributePaths = "customer")
    List<CreditSale> findByStatus(SaleStatus status);

    @EntityGraph(attributePaths = "customer")
    List<CreditSale> findByStatusAndCustomer_AreaRouteIgnoreCase(SaleStatus status, String areaRoute);

    List<CreditSale> findByCustomer_IdOrderBySaleDateDesc(Long customerId);
}