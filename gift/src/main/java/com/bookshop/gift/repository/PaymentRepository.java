package com.bookshop.gift.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bookshop.gift.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

	Optional<Payment> findByOrderGift_OrderGiftId(Long orderGiftId);

	Optional<Payment> findByTransactionId(String transactionId);

	List<Payment> findByStatus(String status);
}
