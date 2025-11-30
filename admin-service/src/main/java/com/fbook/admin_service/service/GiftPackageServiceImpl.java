package com.fbook.admin_service.service;

import com.fbook.admin_service.dto.req.GiftPackageRequest;
import com.fbook.admin_service.dto.res.GiftPackageResponse;
import com.fbook.admin_service.model.GiftPackage;
import com.fbook.admin_service.repository.GiftPackageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GiftPackageServiceImpl implements GiftPackageService {

    private final GiftPackageRepository giftPackageRepository;

    @Override
    @Transactional(readOnly = true)
    public List<GiftPackageResponse> getAllGiftPackages() {
        return giftPackageRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public GiftPackageResponse getGiftPackageById(Long id) {
        GiftPackage giftPackage = giftPackageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gift Package not found with id: " + id));
        return mapToResponse(giftPackage);
    }

    @Override
    public GiftPackageResponse createGiftPackage(GiftPackageRequest request) {
        // Kiểm tra tên gói đã tồn tại chưa
        if (giftPackageRepository.existsByPackageName(request.getPackageName())) {
            throw new RuntimeException("Gift Package name already exists: " + request.getPackageName());
        }

        GiftPackage giftPackage = GiftPackage.builder()
                .packageName(request.getPackageName())
                .packageFee(request.getPackageFee())
                .description(request.getDescription())
                .paperType(request.getPaperType())
                .giftBox(request.getGiftBox())
                .greetingCard(request.getGreetingCard())
                .imageurl(request.getImageurl())
                .build();

        GiftPackage savedGiftPackage = giftPackageRepository.save(giftPackage);
        return mapToResponse(savedGiftPackage);
    }

    @Override
    public GiftPackageResponse updateGiftPackage(Long id, GiftPackageRequest request) {
        GiftPackage giftPackage = giftPackageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gift Package not found with id: " + id));

        // Kiểm tra nếu đổi tên và tên mới đã tồn tại
        if (!giftPackage.getPackageName().equals(request.getPackageName())
                && giftPackageRepository.existsByPackageName(request.getPackageName())) {
            throw new RuntimeException("Gift Package name already exists: " + request.getPackageName());
        }

        // Cập nhật thông tin
        giftPackage.setPackageName(request.getPackageName());
        giftPackage.setPackageFee(request.getPackageFee());
        giftPackage.setDescription(request.getDescription());
        giftPackage.setPaperType(request.getPaperType());
        giftPackage.setGiftBox(request.getGiftBox());
        giftPackage.setGreetingCard(request.getGreetingCard());
        giftPackage.setImageurl(request.getImageurl());

        GiftPackage updatedGiftPackage = giftPackageRepository.save(giftPackage);
        return mapToResponse(updatedGiftPackage);
    }

    @Override
    public void deleteGiftPackage(Long id) {
        if (!giftPackageRepository.existsById(id)) {
            throw new RuntimeException("Gift Package not found with id: " + id);
        }
        giftPackageRepository.deleteById(id);
    }

    // Helper method: Chuyển Entity sang DTO
    private GiftPackageResponse mapToResponse(GiftPackage giftPackage) {
        return GiftPackageResponse.builder()
                .giftPackageid(giftPackage.getGiftPackageid())
                .packageName(giftPackage.getPackageName())
                .packageFee(giftPackage.getPackageFee())
                .description(giftPackage.getDescription())
                .paperType(giftPackage.getPaperType())
                .giftBox(giftPackage.getGiftBox())
                .greetingCard(giftPackage.getGreetingCard())
                .imageurl(giftPackage.getImageurl())
                .build();
    }
}
