package com.fbook.admin_service.repository;

import com.fbook.admin_service.model.GiftPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GiftPackageRepository extends JpaRepository<GiftPackage, Long> {
    // Tìm theo tên gói
    Optional<GiftPackage> findByPackageName(String packageName);

    // Kiểm tra tồn tại theo tên
    boolean existsByPackageName(String packageName);
}
