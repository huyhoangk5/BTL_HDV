package com.bookshop.payment.controller;

import com.bookshop.payment.DTO.PaymentRequestDTO;
import com.bookshop.payment.DTO.PaymentResDTO;
import com.bookshop.payment.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create")
    public ResponseEntity<?> createPayment(@RequestBody PaymentRequestDTO request) throws UnsupportedEncodingException {
        PaymentResDTO response = paymentService.createPaymentUrl(
            request.getAmount(),
            request.getOrderInfo(),
            request.getOrderId()
        );
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/create_payment")
    public ResponseEntity<?> createPaymentTest() throws UnsupportedEncodingException {
        // Test endpoint với giá trị mặc định
        PaymentResDTO response = paymentService.createPaymentUrl(10000L, "Test payment", null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/callback")
    public ResponseEntity<?> paymentCallback(@RequestParam Map<String, String> params) {
        System.out.println("=== PAYMENT CALLBACK ===");
        System.out.println("Params: " + params);
        
        String responseCode = params.get("vnp_ResponseCode");
        String txnRef = params.get("vnp_TxnRef");  // "G20"
        
        System.out.println("ResponseCode: " + responseCode);
        System.out.println("TxnRef: " + txnRef);

        // Bỏ prefix "G" để lấy orderId
        String orderId = txnRef != null && txnRef.startsWith("G") ? txnRef.substring(1) : txnRef;
        System.out.println("OrderId: " + orderId);

        // Cập nhật trạng thái đơn hàng qua Gift Service
        if ("00".equals(responseCode) && orderId != null) {
            try {
                System.out.println("Calling Gift Service to update order status...");
                
                // Tạo RestTemplate với HttpComponentsClientHttpRequestFactory để hỗ trợ PATCH
                org.apache.hc.client5.http.impl.classic.CloseableHttpClient httpClient = 
                    org.apache.hc.client5.http.impl.classic.HttpClients.createDefault();
                org.springframework.http.client.HttpComponentsClientHttpRequestFactory requestFactory = 
                    new org.springframework.http.client.HttpComponentsClientHttpRequestFactory(httpClient);
                
                org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate(requestFactory);
                
                String updateUrl = "http://localhost:8084/api/order-gifts/" + orderId + "/status?status=PAID";
                
                org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
                headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
                org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);
                
                restTemplate.exchange(updateUrl, org.springframework.http.HttpMethod.PATCH, entity, String.class);
                System.out.println("✅ Order status updated successfully to PAID!");
            } catch (Exception e) {
                System.err.println("❌ Error updating order status: " + e.getMessage());
                e.printStackTrace();
            }
        }

        String redirectUrl;
        if ("00".equals(responseCode)) {
            // Thanh toán thành công
            redirectUrl = "http://localhost:8083/front/gift-orders?payment=success&orderId=" + orderId;
        } else {
            // Thanh toán thất bại
            redirectUrl = "http://localhost:8083/front/gift-orders?payment=failed&orderId=" + orderId;
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .header("Location", redirectUrl)
                .build();
    }
}
