package com.example.BankService.Repository;

import com.example.BankService.Entity.BankDiscount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BankDiscountRepository extends JpaRepository<BankDiscount, Long> {
}