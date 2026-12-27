package com.weekpay.retail.repository;

import com.weekpay.retail.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByPhone(String phone);
    Optional<Customer> findByPhone(String phone);
    List<Customer> findByAreaRouteIgnoreCase(String areaRoute);
}