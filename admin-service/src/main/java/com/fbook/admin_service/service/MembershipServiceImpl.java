package com.fbook.admin_service.service;

import com.fbook.admin_service.dto.req.MembershipRequest;
import com.fbook.admin_service.dto.res.MembershipResponse;
import com.fbook.admin_service.dto.res.UserMembershipResponse;
import com.fbook.admin_service.model.*;
import com.fbook.admin_service.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Transactional
public class MembershipServiceImpl implements MembershipService {

    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final BanksDiscountRepository banksDiscountRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MembershipResponse> getAllMemberships() {
        return membershipRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipResponse getMembershipById(Long id) {
        Membership membership = membershipRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Membership not found with id: " + id));
        return mapToResponse(membership);
    }

    @Override
    public MembershipResponse createMembership(MembershipRequest request) {
        // Validate user
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.getUserId()));

        // Kiểm tra user đã có membership chưa
        if (membershipRepository.existsByUser_Id(request.getUserId())) {
            throw new RuntimeException("User already has a membership");
        }

        // Tính toán giá membership
        MembershipCalculation calc = calculateMembership(
                request.getMembershipType(),
                request.getMonths(),
                request.getBankType()
        );

        // Tạo membership mới
        Membership membership = Membership.builder()
                .user(user)
                .membershipType(request.getMembershipType())
                .discountPercent(calc.discountPercent)
                .totalAmount(calc.totalAmount)
                .months(request.getMonths())
                .bankType(request.getBankType())
                .status("ACTIVE")
                .expiresAt(LocalDateTime.now().plusMonths(request.getMonths()))
                .build();

        Membership saved = membershipRepository.save(membership);
        return mapToResponse(saved);
    }

    @Override
    public MembershipResponse updateMembership(Long id, MembershipRequest request) {
        Membership membership = membershipRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Membership not found with id: " + id));

        // Validate user nếu thay đổi
        if (!membership.getUser().getId().equals(request.getUserId())) {
            User newUser = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + request.getUserId()));
            membership.setUser(newUser);
        }

        // Tính toán lại giá
        MembershipCalculation calc = calculateMembership(
                request.getMembershipType(),
                request.getMonths(),
                request.getBankType()
        );

        // Cập nhật thông tin
        membership.setMembershipType(request.getMembershipType());
        membership.setDiscountPercent(calc.discountPercent);
        membership.setTotalAmount(calc.totalAmount);
        membership.setMonths(request.getMonths());
        membership.setBankType(request.getBankType());
        membership.setExpiresAt(membership.getCreatedAt().plusMonths(request.getMonths()));

        Membership updated = membershipRepository.save(membership);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserMembershipResponse> getAllUsersWithMembership() {
        List<User> allUsers = userRepository.findAll();

        return allUsers.stream()
                .map(user -> {
                    // Tìm membership của user (nếu có)
                    Membership membership = membershipRepository
                            .findByUser_Id(user.getId())
                            .orElse(null);

                    return UserMembershipResponse.builder()
                            .userId(user.getId())
                            .userName(user.getUserName())
                            .email(user.getEmail())
                            .fullName(user.getFullName())
                            .phone(user.getPhone())
                            .membershipId(membership != null ? membership.getId() : null)
                            .membershipType(membership != null ? membership.getMembershipType() : null)
                            .discountPercent(membership != null ? membership.getDiscountPercent() : null)
                            .status(membership != null ? membership.getStatus() : null)
                            .expiresAt(membership != null ? membership.getExpiresAt() : null)
                            .build();
                })
                .collect(Collectors.toList());
    }

    // Helper: Tính toán membership
    private MembershipCalculation calculateMembership(String type, Integer months, String bankType) {
        // Giá cơ bản theo loại membership (VNĐ/tháng)
        BigDecimal basePricePerMonth = switch (type) {
            case "SILVER" -> new BigDecimal("100000");  // 100k/tháng
            case "GOLD" -> new BigDecimal("200000");    // 200k/tháng
            case "PLATINUM" -> new BigDecimal("300000"); // 300k/tháng
            default -> throw new RuntimeException("Invalid membership type: " + type);
        };

        // Discount percent theo loại membership
        BigDecimal membershipDiscount = switch (type) {
            case "SILVER" -> new BigDecimal("5.00");
            case "GOLD" -> new BigDecimal("15.00");
            case "PLATINUM" -> new BigDecimal("25.00");
            default -> BigDecimal.ZERO;
        };

        // Tính tổng tiền trước khi giảm giá ngân hàng
        BigDecimal totalBeforeDiscount = basePricePerMonth.multiply(new BigDecimal(months));

        // Lấy discount từ ngân hàng (nếu có)
        BigDecimal bankDiscount = BigDecimal.ZERO;
        if (bankType != null && !bankType.isEmpty()) {
            BanksDiscount bank = banksDiscountRepository.findByBankName(bankType).orElse(null);
            if (bank != null) {
                bankDiscount = new BigDecimal(bank.getDiscountPercent());
            }
        }

        // Áp dụng giảm giá ngân hàng
        BigDecimal discountAmount = totalBeforeDiscount
                .multiply(bankDiscount)
                .divide(new BigDecimal("100"));

        BigDecimal finalAmount = totalBeforeDiscount.subtract(discountAmount);

        return new MembershipCalculation(membershipDiscount, finalAmount);
    }

    // Helper: Map to Response
    private MembershipResponse mapToResponse(Membership membership) {
        return MembershipResponse.builder()
                .id(membership.getId())
                .userId(membership.getUser().getId())
                .userName(membership.getUser().getUserName())
                .userEmail(membership.getUser().getEmail())
                .userFullName(membership.getUser().getFullName())
                .membershipType(membership.getMembershipType())
                .discountPercent(membership.getDiscountPercent())
                .totalAmount(membership.getTotalAmount())
                .months(membership.getMonths())
                .bankType(membership.getBankType())
                .status(membership.getStatus())
                .createdAt(membership.getCreatedAt())
                .expiresAt(membership.getExpiresAt())
                .build();
    }

    // Inner class cho calculation result
    @lombok.Data
    @lombok.AllArgsConstructor
    private static class MembershipCalculation {
        private BigDecimal discountPercent;
        private BigDecimal totalAmount;
    }
}
