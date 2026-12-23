package com.example.bank.payment.repository;

import com.example.bank.payment.domain.Transfer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, String> {
    List<Transfer> findByCustomerIdOrderByCreatedAtDesc(String customerId);
}
