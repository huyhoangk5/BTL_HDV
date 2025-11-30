package com.bookshop.gift.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bookshop.gift.dto.ApiResponse;
import com.bookshop.gift.entity.GiftPackage;
import com.bookshop.gift.service.GiftPackageService;

@RestController
@RequestMapping("/api/gift-packages")
// CORS handled by Gateway
public class GiftPackageController {

	private final GiftPackageService giftPackageService;

	@Autowired
	public GiftPackageController(GiftPackageService giftPackageService) {
		this.giftPackageService = giftPackageService;
	}

	@GetMapping
	public ResponseEntity<ApiResponse<List<GiftPackage>>> getAllGiftPackages() {
		List<GiftPackage> giftPackages = giftPackageService.getAllGiftPackages();
		return ResponseEntity.ok(ApiResponse.success(giftPackages));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<GiftPackage>> getGiftPackageById(@PathVariable Long id) {
		try {
			GiftPackage giftPackage = giftPackageService.getGiftPackageById(id);
			return ResponseEntity.ok(ApiResponse.success(giftPackage));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(e.getMessage()));
		}
	}

	@GetMapping("/search")
	public ResponseEntity<ApiResponse<List<GiftPackage>>> searchGiftPackages(@RequestParam String packageName) {
		List<GiftPackage> giftPackages = giftPackageService.searchGiftPackages(packageName);
		return ResponseEntity.ok(ApiResponse.success(giftPackages));
	}
}
