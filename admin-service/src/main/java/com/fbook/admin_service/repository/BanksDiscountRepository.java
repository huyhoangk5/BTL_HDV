package com.fbook.admin_service.repository;

import com.fbook.admin_service.model.BanksDiscount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BanksDiscountRepository extends JpaRepository<BanksDiscount, Long> {
    Optional<BanksDiscount> findByBankName(String bankName);
    boolean existsByBankName(String bankName);
}
