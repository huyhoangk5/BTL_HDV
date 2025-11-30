package com.bookshop.gift.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bookshop.gift.entity.GiftPackage;
import com.bookshop.gift.repository.GiftPackageRepository;

@Service
public class GiftPackageService {

	private final GiftPackageRepository giftPackageRepository;

	@Autowired
	public GiftPackageService(GiftPackageRepository giftPackageRepository) {
		this.giftPackageRepository = giftPackageRepository;
	}

	public List<GiftPackage> getAllGiftPackages() {
		return giftPackageRepository.findAll();
	}

	public GiftPackage getGiftPackageById(Long id) {
		return giftPackageRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Gift package not found with id: " + id));
	}

	public List<GiftPackage> searchGiftPackages(String packageName) {
		return giftPackageRepository.findByPackageNameContainingIgnoreCase(packageName);
	}
}
