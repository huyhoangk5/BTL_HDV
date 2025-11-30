package com.fbook.admin_service.controller;

import com.fbook.admin_service.dto.req.GiftPackageRequest;
import com.fbook.admin_service.dto.res.GiftPackageResponse;
import com.fbook.admin_service.service.GiftPackageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/gift-packages")
@RequiredArgsConstructor
public class GiftPackageController {

    private final GiftPackageService giftPackageService;

    // GET: Lấy tất cả Gift Packages
    @GetMapping
    public ResponseEntity<List<GiftPackageResponse>> getAllGiftPackages() {
        List<GiftPackageResponse> giftPackages = giftPackageService.getAllGiftPackages();
        return ResponseEntity.ok(giftPackages);
    }

    // GET: Lấy Gift Package theo ID
    @GetMapping("/{id}")
    public ResponseEntity<GiftPackageResponse> getGiftPackageById(@PathVariable Long id) {
        GiftPackageResponse giftPackage = giftPackageService.getGiftPackageById(id);
        return ResponseEntity.ok(giftPackage);
    }

    // POST: Tạo mới Gift Package
    @PostMapping
    public ResponseEntity<GiftPackageResponse> createGiftPackage(@RequestBody GiftPackageRequest request) {
        GiftPackageResponse createdGiftPackage = giftPackageService.createGiftPackage(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdGiftPackage);
    }

    // PUT: Cập nhật Gift Package
    @PutMapping("/{id}")
    public ResponseEntity<GiftPackageResponse> updateGiftPackage(
            @PathVariable Long id,
            @RequestBody GiftPackageRequest request) {
        GiftPackageResponse updatedGiftPackage = giftPackageService.updateGiftPackage(id, request);
        return ResponseEntity.ok(updatedGiftPackage);
    }

    // DELETE: Xóa Gift Package
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGiftPackage(@PathVariable Long id) {
        giftPackageService.deleteGiftPackage(id);
        return ResponseEntity.noContent().build();
    }
}
