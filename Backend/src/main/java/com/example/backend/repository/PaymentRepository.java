package com.example.backend.repository;

import com.example.backend.model.payment.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

public interface PaymentRepository extends JpaRepository <Payment, Long> {
}
