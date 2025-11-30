package com.bookshop.gift.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bookshop.gift.client.PaymentServiceClient;
import com.bookshop.gift.dto.ApiResponse;
import com.bookshop.gift.dto.PaymentResDTO;
import com.bookshop.gift.entity.OrderGift;
import com.bookshop.gift.service.OrderGiftService;

/**
 * Controller xử lý thanh toán cho Gift Service
 * Gọi Payment Service (port 8080) qua PaymentServiceClient theo kiến trúc SOA
 * 
 * Endpoint: /api/gift-payments
 * 
 * Kiến trúc SOA:
 * Gift Service (8386) <--REST API--> Payment Service (8080) <---> VNPay
 */
@RestController
@RequestMapping("/api/gift-payments")
@org.springframework.web.bind.annotation.CrossOrigin(origins = "*")
public class GiftPaymentController {
    
    private final PaymentServiceClient paymentServiceClient;
    private final OrderGiftService orderGiftService;
    
    @Autowired
    public GiftPaymentController(
            PaymentServiceClient paymentServiceClient,
            OrderGiftService orderGiftService) {
        this.paymentServiceClient = paymentServiceClient;
        this.orderGiftService = orderGiftService;
    }
    
    /**
     * API tạo VNPay payment cho đơn hàng gift
     * Method: POST
     * Endpoint: /api/gift-payments/vnpay/create
     * 
     * @param request Map chứa orderGiftId
     * @return ResponseEntity chứa VNPay payment URL
     * 
     * Flow:
     * 1. Lấy thông tin đơn hàng từ Gift Service
     * 2. Gọi Payment Service (port 8080) để tạo VNPay URL
     * 3. Trả về URL thanh toán cho frontend
     * 4. Frontend redirect user đến VNPay
     * 
     * Request body:
     * {
     *   "orderGiftId": 123
     * }
     * 
     * Response:
     * {
     *   "success": true,
     *   "message": "VNPay payment created successfully",
     *   "data": {
     *     "status": "OK",
     *     "message": "Success",
     *     "URL": "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?..."
     *   }
     * }
     */
    @PostMapping("/vnpay/create")
    public ResponseEntity<ApiResponse<PaymentResDTO>> createVNPayPayment(
            @RequestBody Map<String, Object> request) {
        try {
            // Lấy orderGiftId từ request
            Long orderGiftId = ((Number) request.get("orderGiftId")).longValue();
            
            // Lấy thông tin đơn hàng
            OrderGift orderGift = orderGiftService.getOrderGiftById(orderGiftId);
            
            // Kiểm tra đơn hàng chưa thanh toán
            if ("PAID".equals(orderGift.getStatus()) || "COMPLETED".equals(orderGift.getStatus())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Order has already been paid"));
            }
            
            // Tạo order info
            String orderInfo = "Thanh toan don hang gift #" + orderGiftId;
            
            // Gọi Payment Service để tạo VNPay payment URL
            PaymentResDTO paymentResponse = paymentServiceClient.createVNPayPayment(
                orderGiftId,
                orderGift.getTotalAmount().longValue(),
                orderInfo
            );
            
            return ResponseEntity.ok(
                ApiResponse.success("VNPay payment created successfully", paymentResponse)
            );
            
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to create VNPay payment: " + e.getMessage()));
        }
    }
    
    /**
     * API xác nhận thanh toán thành công từ frontend
     * Method: POST
     * Endpoint: /api/gift-payments/confirm-payment
     * 
     * @param request Map chứa orderGiftId
     * @return ResponseEntity
     * 
     * Flow:
     * 1. Frontend gọi endpoint này sau khi redirect về từ VNPay
     * 2. Cập nhật trạng thái đơn hàng thành PAID
     * 3. Trả về kết quả
     */
    @PostMapping("/confirm-payment")
    public ResponseEntity<ApiResponse<String>> confirmPayment(
            @RequestBody Map<String, Object> request) {
        try {
            Long orderGiftId = ((Number) request.get("orderGiftId")).longValue();
            
            // Cập nhật trạng thái đơn hàng
            orderGiftService.updateOrderGiftStatus(orderGiftId, "PAID");
            
            return ResponseEntity.ok(
                ApiResponse.success("Order status updated to PAID", "success")
            );
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Error confirming payment: " + e.getMessage()));
        }
    }
}
