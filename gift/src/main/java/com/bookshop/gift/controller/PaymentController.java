package com.bookshop.gift.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bookshop.gift.dto.ApiResponse;
import com.bookshop.gift.dto.CreatePaymentRequest;
import com.bookshop.gift.entity.Payment;
import com.bookshop.gift.service.PaymentService;

import jakarta.validation.Valid;
import java.util.Map;

/**
 * Controller xử lý các API liên quan đến thanh toán
 * Endpoint: /api/payments
 * 
 * Hỗ trợ:
 * - Thanh toán thông thường (COD, Credit Card, Bank Transfer)
 * - Thanh toán qua VNPay (QR Code, Payment Gateway)
 */
@RestController
@RequestMapping("/api/payments")
@org.springframework.web.bind.annotation.CrossOrigin(origins = "*")
public class PaymentController {

	private final PaymentService paymentService;

	/**
	 * Constructor - Inject PaymentService
	 * @param paymentService Service xử lý logic thanh toán
	 */
	@Autowired
	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	/**
	 * API tạo bản ghi thanh toán mới
	 * Method: POST
	 * Endpoint: /api/payments
	 * 
	 * @param request Thông tin thanh toán (orderGiftId, paymentMethod, transactionId)
	 * @return ResponseEntity chứa thông tin thanh toán vừa tạo
	 * 
	 * Flow:
	 * 1. Tạo bản ghi Payment với status = PENDING
	 * 2. Liên kết với OrderGift tương ứng
	 * 3. Trả về thông tin payment
	 */
	@PostMapping
	public ResponseEntity<ApiResponse<Payment>> createPayment(@Valid @RequestBody CreatePaymentRequest request) {
		try {
			Payment payment = paymentService.createPayment(request);
			return ResponseEntity.status(HttpStatus.CREATED)
					.body(ApiResponse.success("Payment created successfully", payment));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(e.getMessage()));
		}
	}

	/**
	 * API xử lý thanh toán thành công
	 * Method: POST
	 * Endpoint: /api/payments/{id}/process
	 * 
	 * @param id ID của payment cần xử lý
	 * @return ResponseEntity chứa payment đã được cập nhật
	 * 
	 * Flow:
	 * 1. Cập nhật status payment = COMPLETED
	 * 2. Cập nhật paidAt = thời gian hiện tại
	 * 3. Cập nhật status đơn hàng = CONFIRMED
	 * 4. Cập nhật paidAt của đơn hàng
	 * 
	 * Sử dụng khi: Nhận callback từ VNPay hoặc xác nhận thanh toán COD
	 */
	@PostMapping("/{id}/process")
	public ResponseEntity<ApiResponse<Payment>> processPayment(@PathVariable Long id) {
		try {
			Payment payment = paymentService.processPayment(id);
			return ResponseEntity.ok(ApiResponse.success("Payment processed successfully", payment));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(e.getMessage()));
		}
	}

	/**
	 * API đánh dấu thanh toán thất bại
	 * Method: POST
	 * Endpoint: /api/payments/{id}/fail?reason={reason}
	 * 
	 * @param id ID của payment
	 * @param reason Lý do thất bại (optional)
	 * @return ResponseEntity chứa payment đã được cập nhật
	 * 
	 * Flow:
	 * 1. Cập nhật status payment = FAILED
	 * 2. Giữ nguyên status đơn hàng (có thể retry thanh toán)
	 * 
	 * Sử dụng khi: VNPay trả về lỗi hoặc user hủy thanh toán
	 */
	@PostMapping("/{id}/fail")
	public ResponseEntity<ApiResponse<Payment>> failPayment(@PathVariable Long id,
			@RequestParam(required = false) String reason) {
		try {
			Payment payment = paymentService.failPayment(id, reason);
			return ResponseEntity.ok(ApiResponse.success("Payment marked as failed", payment));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(e.getMessage()));
		}
	}

	/**
	 * API hoàn tiền
	 * Method: POST
	 * Endpoint: /api/payments/{id}/refund
	 * 
	 * @param id ID của payment cần hoàn tiền
	 * @return ResponseEntity chứa payment đã được cập nhật
	 * 
	 * Flow:
	 * 1. Kiểm tra payment đã COMPLETED chưa
	 * 2. Cập nhật status payment = REFUNDED
	 * 3. Cập nhật status đơn hàng = CANCELLED
	 * 
	 * Sử dụng khi: User yêu cầu hủy đơn sau khi đã thanh toán
	 */
	@PostMapping("/{id}/refund")
	public ResponseEntity<ApiResponse<Payment>> refundPayment(@PathVariable Long id) {
		try {
			Payment payment = paymentService.refundPayment(id);
			return ResponseEntity.ok(ApiResponse.success("Payment refunded successfully", payment));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(e.getMessage()));
		}
	}

	/**
	 * API lấy thông tin thanh toán theo ID
	 * Method: GET
	 * Endpoint: /api/payments/{id}
	 * 
	 * @param id ID của payment
	 * @return ResponseEntity chứa thông tin payment
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<Payment>> getPaymentById(@PathVariable Long id) {
		try {
			Payment payment = paymentService.getPaymentById(id);
			return ResponseEntity.ok(ApiResponse.success(payment));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(e.getMessage()));
		}
	}

	/**
	 * API lấy thông tin thanh toán theo Order Gift ID
	 * Method: GET
	 * Endpoint: /api/payments/order-gift/{orderGiftId}
	 * 
	 * @param orderGiftId ID của đơn hàng
	 * @return ResponseEntity chứa thông tin payment của đơn hàng
	 * 
	 * Sử dụng để: Kiểm tra trạng thái thanh toán của một đơn hàng
	 */
	@GetMapping("/order-gift/{orderGiftId}")
	public ResponseEntity<ApiResponse<Payment>> getPaymentByOrderGiftId(@PathVariable Long orderGiftId) {
		try {
			Payment payment = paymentService.getPaymentByOrderGiftId(orderGiftId);
			return ResponseEntity.ok(ApiResponse.success(payment));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(e.getMessage()));
		}
	}

	/**
	 * API lấy thông tin thanh toán theo Transaction ID
	 * Method: GET
	 * Endpoint: /api/payments/transaction/{transactionId}
	 * 
	 * @param transactionId Mã giao dịch từ VNPay hoặc hệ thống thanh toán khác
	 * @return ResponseEntity chứa thông tin payment
	 * 
	 * Sử dụng để: Tra cứu giao dịch từ mã VNPay trả về
	 */
	@GetMapping("/transaction/{transactionId}")
	public ResponseEntity<ApiResponse<Payment>> getPaymentByTransactionId(@PathVariable String transactionId) {
		try {
			Payment payment = paymentService.getPaymentByTransactionId(transactionId);
			return ResponseEntity.ok(ApiResponse.success(payment));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(e.getMessage()));
		}
	}

	/**
	 * API lấy danh sách tất cả thanh toán
	 * Method: GET
	 * Endpoint: /api/payments
	 * 
	 * @return ResponseEntity chứa danh sách tất cả payment
	 * 
	 * Sử dụng cho: Admin xem tất cả giao dịch thanh toán
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<List<Payment>>> getAllPayments() {
		List<Payment> payments = paymentService.getAllPayments();
		return ResponseEntity.ok(ApiResponse.success(payments));
	}

	/**
	 * API lấy danh sách thanh toán theo trạng thái
	 * Method: GET
	 * Endpoint: /api/payments/status/{status}
	 * 
	 * @param status Trạng thái thanh toán (PENDING, COMPLETED, FAILED, REFUNDED)
	 * @return ResponseEntity chứa danh sách payment có trạng thái tương ứng
	 * 
	 * Sử dụng cho: Admin lọc giao dịch theo trạng thái
	 */
	@GetMapping("/status/{status}")
	public ResponseEntity<ApiResponse<List<Payment>>> getPaymentsByStatus(@PathVariable String status) {
		List<Payment> payments = paymentService.getPaymentsByStatus(status);
		return ResponseEntity.ok(ApiResponse.success(payments));
	}


}
