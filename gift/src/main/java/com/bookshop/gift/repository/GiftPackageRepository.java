package com.bookshop.gift.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bookshop.gift.entity.GiftPackage;

public interface GiftPackageRepository extends JpaRepository<GiftPackage, Long> {
	List<GiftPackage> findByPackageNameContainingIgnoreCase(String packageName);
}
