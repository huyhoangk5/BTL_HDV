package com.example.MemberShipServiceV2.Service;

import com.example.MemberShipServiceV2.Client.BankClient;
import com.example.MemberShipServiceV2.Entity.Membership;
import com.example.MemberShipServiceV2.Entity.User;
import com.example.MemberShipServiceV2.Repository.MembershipRepository;
import com.example.MemberShipServiceV2.Repository.UserRepository;
import com.example.MemberShipServiceV2.dto.MembershipRequest;
import lombok.RequiredArgsConstructor; // Dùng cái này
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor // Tự động tạo constructor cho các trường 'final'
public class MembershipService {

    // Phải là 'final' để @RequiredArgsConstructor hoạt động
    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final BankClient bankClient;

    // Tạo một map chứa chiết khấu theo loại thẻ (để backend tự quản lý)
    private static final Map<String, Double> MEMBERSHIP_DISCOUNTS = new HashMap<>();
    static {
        MEMBERSHIP_DISCOUNTS.put("bronze", 5.0);
        MEMBERSHIP_DISCOUNTS.put("silver", 10.0);
        MEMBERSHIP_DISCOUNTS.put("gold", 15.0);
    }

    private static final Map<String, Double> MEMBERSHIP_PRICES = new HashMap<>();
    static {
        MEMBERSHIP_PRICES.put("bronze", 200000.0);
        MEMBERSHIP_PRICES.put("silver", 350000.0);
        MEMBERSHIP_PRICES.put("gold", 500000.0);
    }

    public Membership register(MembershipRequest request) {
        // 1. XỬ LÝ USER
        User user = userRepository.findByUserName(request.getUserName()).orElse(null);

        if (user == null) {
            // Nếu chưa có thì tạo mới
            user = User.builder()
                    .fullName(request.getFullName())
                    .email(request.getEmail())
                    .phone(request.getPhone())
                    .address(request.getAddress())
                    // SỬA LỖI: Tạo username ngẫu nhiên để tránh trùng lặp (Unique Key)
                    .userName(request.getEmail().split("@")[0] + "_" + UUID.randomUUID().toString().substring(0, 5))
                    .password("123456")
                    .build();
            // Lưu User mới ngay lập tức để có userId
            user = userRepository.save(user);
        } else {
            // Nếu user đã tồn tại, cập nhật thông tin mới nhất
            user.setFullName(request.getFullName());
            user.setPhone(request.getPhone());
            user.setAddress(request.getAddress());
            user = userRepository.save(user);
        }

        // 2. TÍNH TOÁN TIỀN
        double bankDiscountPercent = bankClient.getDiscount(request.getBankType());
        double membershipDiscountPercent = MEMBERSHIP_DISCOUNTS.getOrDefault(request.getMembershipType(), 0.0);
        double basePricePerMonth = MEMBERSHIP_PRICES.getOrDefault(request.getMembershipType(), 0.0);

        double subtotal = basePricePerMonth * request.getMonths();
        double totalDiscountPercent = bankDiscountPercent + membershipDiscountPercent;
        double discountAmount = subtotal * (totalDiscountPercent / 100);
        double finalTotalAmount = subtotal - discountAmount;

        // 3. TẠO MEMBERSHIP
        Membership membership = Membership.builder()
                .membershipType(request.getMembershipType())
                .months(request.getMonths())
                .bankType(request.getBankType())
                .discountPercent(totalDiscountPercent)
                .totalAmount(finalTotalAmount)
                .user(user) // Gán user đã được managed (đã lưu) vào
                .build();

        // 4. LƯU MEMBERSHIP
        return membershipRepository.save(membership);
    }
}
