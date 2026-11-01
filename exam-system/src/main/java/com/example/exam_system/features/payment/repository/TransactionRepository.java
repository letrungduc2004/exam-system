package com.example.exam_system.features.payment.repository;

import com.example.exam_system.features.payment.entity.TransactionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionDetail, Long> {
}
