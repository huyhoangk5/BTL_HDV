package com.fbook.admin_service.service;

import com.fbook.admin_service.dto.req.GiftPackageRequest;
import com.fbook.admin_service.dto.res.GiftPackageResponse;
import java.util.List;

public interface GiftPackageService {
    List<GiftPackageResponse> getAllGiftPackages();
    GiftPackageResponse getGiftPackageById(Long id);
    GiftPackageResponse createGiftPackage(GiftPackageRequest request);
    GiftPackageResponse updateGiftPackage(Long id, GiftPackageRequest request);
    void deleteGiftPackage(Long id);
}
