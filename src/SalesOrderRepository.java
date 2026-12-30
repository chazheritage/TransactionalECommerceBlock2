package com.example.ecommerce.repository;

import com.example.ecommerce.model.SalesOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.Optional;

import java.util.List;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Integer> {

    List<SalesOrder> findByCustomerCustomerIdOrderByOrderDateDesc(
            Integer customerId
    );

    @EntityGraph(attributePaths = {"customer"})
    Optional<SalesOrder> findWithCustomerByOrderId(Integer orderId);
}