package com.fbook.admin_service.service;

import com.fbook.admin_service.dto.*;
import com.fbook.admin_service.dto.res.OrderGiftDetailResponse;
import com.fbook.admin_service.dto.res.OrderGiftListResponse;
import com.fbook.admin_service.model.OrderGift;
import com.fbook.admin_service.model.OrderGiftDetail;
import com.fbook.admin_service.repository.OrderGiftRepository;
import com.fbook.admin_service.repository.OrderGiftDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderGiftServiceImpl implements OrderGiftService {

    private final OrderGiftRepository orderGiftRepository;
    private final OrderGiftDetailRepository orderGiftDetailRepository;

    @Override
    public List<OrderGiftListResponse> getAllOrderGifts() {
        List<OrderGift> orderGifts = orderGiftRepository.findAll();
        return orderGifts.stream()
                .map(this::mapToListResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OrderGiftDetailResponse getOrderGiftById(Long id) {
        OrderGift orderGift = orderGiftRepository.findByIdWithDetails(id);

        if (orderGift == null) {
            throw new RuntimeException("Order Gift not found with id: " + id);
        }

        // Lấy danh sách chi tiết sách
        List<OrderGiftDetail> details = orderGiftDetailRepository
                .findByOrderGift_OrderGiftid(id);

        return mapToDetailResponse(orderGift, details);
    }

    @Override
    public List<OrderGiftListResponse> getOrderGiftsByStatus(String status) {
        List<OrderGift> orderGifts = orderGiftRepository.findByStatus(status);
        return orderGifts.stream()
                .map(this::mapToListResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderGiftListResponse> getOrderGiftsByUserId(Long userId) {
        List<OrderGift> orderGifts = orderGiftRepository.findByUser_Id(userId);
        return orderGifts.stream()
                .map(this::mapToListResponse)
                .collect(Collectors.toList());
    }

    // Helper: Map to List Response (Summary)
    private OrderGiftListResponse mapToListResponse(OrderGift orderGift) {
        return OrderGiftListResponse.builder()
                .orderGiftId(orderGift.getOrderGiftid())
                .userId(orderGift.getUser() != null ? orderGift.getUser().getId() : null)
                .userName(orderGift.getUser() != null ? orderGift.getUser().getUserName() : null)
                .userEmail(orderGift.getUser() != null ? orderGift.getUser().getEmail() : null)
                .userFullName(orderGift.getUser() != null ? orderGift.getUser().getFullName() : null)
                .giftPackageId(orderGift.getGiftPackage() != null ?
                        orderGift.getGiftPackage().getGiftPackageid() : null)
                .giftPackageName(orderGift.getGiftPackage() != null ?
                        orderGift.getGiftPackage().getPackageName() : null)
                .giftPackageFee(orderGift.getGiftPackage() != null ?
                        orderGift.getGiftPackage().getPackageFee() : null)
                .recipientName(orderGift.getRecipientName())
                .recipientPhone(orderGift.getRecipientPhone())
                .recipientAddress(orderGift.getRecipientAddress())
                .totalAmount(orderGift.getTotalAmount())
                .status(orderGift.getStatus())
                .paymentMethod(orderGift.getPaymentMethod())
                .deliveryMethod(orderGift.getDeliveryMethod())
                .deliveryDate(orderGift.getDeliveryDate())
                .createdAt(orderGift.getCreateAt())
                .paidAt(orderGift.getPaidAt())
                .build();
    }

    // Helper: Map to Detail Response (Full info)
    private OrderGiftDetailResponse mapToDetailResponse(
            OrderGift orderGift,
            List<OrderGiftDetail> details) {

        // Map User
        UserSimpleDTO userDTO = null;
        if (orderGift.getUser() != null) {
            userDTO = UserSimpleDTO.builder()
                    .userId(orderGift.getUser().getId())
                    .userName(orderGift.getUser().getUserName())
                    .email(orderGift.getUser().getEmail())
                    .fullName(orderGift.getUser().getFullName())
                    .phone(orderGift.getUser().getPhone())
                    .address(orderGift.getUser().getAddress())
                    .build();
        }

        // Map Gift Package
        GiftPackageSimpleDTO giftPackageDTO = null;
        if (orderGift.getGiftPackage() != null) {
            giftPackageDTO = GiftPackageSimpleDTO.builder()
                    .giftPackageId(orderGift.getGiftPackage().getGiftPackageid())
                    .packageName(orderGift.getGiftPackage().getPackageName())
                    .packageFee(orderGift.getGiftPackage().getPackageFee())
                    .description(orderGift.getGiftPackage().getDescription())
                    .paperType(orderGift.getGiftPackage().getPaperType())
                    .giftBox(orderGift.getGiftPackage().getGiftBox())
                    .greetingCard(orderGift.getGiftPackage().getGreetingCard())
                    .imageUrl(orderGift.getGiftPackage().getImageurl())
                    .build();
        }

        // Map Order Details (Books)
        List<OrderGiftItemDTO> itemDTOs = details.stream()
                .map(detail -> OrderGiftItemDTO.builder()
                        .detailId(detail.getId())
                        .bookId(detail.getBook() != null ? detail.getBook().getBookId() : null)
                        .bookTitle(detail.getBook() != null ? detail.getBook().getTitle() : null)
                        .bookAuthor(detail.getBook() != null ? detail.getBook().getAuthor() : null)
                        .bookCoverImage(detail.getBook() != null ?
                                detail.getBook().getCoverImageurl() : null)
                        .quantity(detail.getQuantity())
                        .price(detail.getPrice())
                        .subtotal(detail.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        // Return full response
        return OrderGiftDetailResponse.builder()
                .orderGiftId(orderGift.getOrderGiftid())
                .user(userDTO)
                .giftPackage(giftPackageDTO)
                .orderDetails(itemDTOs)
                .recipientName(orderGift.getRecipientName())
                .recipientPhone(orderGift.getRecipientPhone())
                .recipientAddress(orderGift.getRecipientAddress())
                .message(orderGift.getMessage())
                .deliveryMethod(orderGift.getDeliveryMethod())
                .deliveryDate(orderGift.getDeliveryDate())
                .shippingFee(orderGift.getShippingFee())
                .giftWrapFee(orderGift.getGiftWrapFee())
                .totalAmount(orderGift.getTotalAmount())
                .status(orderGift.getStatus())
                .paymentMethod(orderGift.getPaymentMethod())
                .transactionId(orderGift.getTransactionid())
                .createdAt(orderGift.getCreateAt())
                .paidAt(orderGift.getPaidAt())
                .build();
    }
}