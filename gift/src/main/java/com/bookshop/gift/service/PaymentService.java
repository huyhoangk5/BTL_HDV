package com.bookshop.gift.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookshop.gift.dto.CreatePaymentRequest;
import com.bookshop.gift.entity.OrderGift;
import com.bookshop.gift.entity.Payment;
import com.bookshop.gift.repository.OrderGiftRepository;
import com.bookshop.gift.repository.PaymentRepository;

/**
 * Service xử lý logic nghiệp vụ liên quan đến thanh toán
 * 
 * Chức năng chính:
 * - Tạo bản ghi thanh toán
 * - Xử lý thanh toán thành công/thất bại
 * - Hoàn tiền
 * - Quản lý trạng thái thanh toán và đồng bộ với đơn hàng
 */
@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final OrderGiftRepository orderGiftRepository;

	/**
	 * Constructor - Inject các repository cần thiết
	 */
	@Autowired
	public PaymentService(PaymentRepository paymentRepository, OrderGiftRepository orderGiftRepository) {
		this.paymentRepository = paymentRepository;
		this.orderGiftRepository = orderGiftRepository;
	}

	/**
	 * Tạo bản ghi thanh toán mới
	 * 
	 * @param request Thông tin thanh toán (orderGiftId, paymentMethod, transactionId)
	 * @return Payment đã được tạo
	 * @throws RuntimeException nếu đơn hàng không tồn tại hoặc đã có payment
	 * 
	 * Flow:
	 * 1. Validate đơn hàng tồn tại
	 * 2. Kiểm tra đơn hàng chưa có payment (mỗi đơn chỉ có 1 payment)
	 * 3. Generate transaction ID nếu không được cung cấp
	 * 4. Tạo Payment với status = PENDING
	 * 5. Lưu vào database
	 * 
	 * LƯU Ý: Hàm này chỉ tạo bản ghi, chưa xử lý thanh toán
	 * Thanh toán được xử lý ở processPayment()
	 */
	@Transactional
	public Payment createPayment(CreatePaymentRequest request) {
		// Bước 1: Validate đơn hàng tồn tại
		OrderGift orderGift = orderGiftRepository.findById(request.getOrderGiftId())
				.orElseThrow(() -> new RuntimeException("Order gift not found"));

		// Bước 2: Kiểm tra đơn hàng chưa có payment
		if (paymentRepository.findByOrderGift_OrderGiftId(request.getOrderGiftId()).isPresent()) {
			throw new RuntimeException("Payment already exists for this order");
		}

		// Bước 3: Generate transaction ID nếu không có
		String transactionId = request.getTransactionId();
		if (transactionId == null || transactionId.trim().isEmpty()) {
			transactionId = generateTransactionId();
		}

		// Bước 4: Tạo Payment
		Payment payment = new Payment();
		payment.setOrderGift(orderGift);
		payment.setTransactionId(transactionId);
		payment.setPaymentMethod(request.getPaymentMethod());
		payment.setStatus("PENDING"); // Trạng thái ban đầu: Chờ thanh toán
		payment.setCreateAt(LocalDateTime.now());

		return paymentRepository.save(payment);
	}

	/**
	 * Generate mã giao dịch tự động
	 * 
	 * @return String transaction ID dạng "TXN-{timestamp}-{random4digits}"
	 * 
	 * Ví dụ: TXN-1700123456789-1234
	 */
	private String generateTransactionId() {
		return "TXN-" + System.currentTimeMillis() + "-" + 
		       String.format("%04d", (int)(Math.random() * 10000));
	}

	/**
	 * Xử lý thanh toán thành công
	 * 
	 * @param paymentId ID của payment cần xử lý
	 * @return Payment đã được cập nhật
	 * @throws RuntimeException nếu payment không tồn tại hoặc đã được xử lý
	 * 
	 * Flow:
	 * 1. Lấy thông tin payment
	 * 2. Kiểm tra status = PENDING (chưa xử lý)
	 * 3. Cập nhật payment:
	 *    - status = COMPLETED
	 *    - paidAt = thời gian hiện tại
	 * 4. Cập nhật đơn hàng:
	 *    - status = PAID (đã thanh toán)
	 *    - paidAt = thời gian hiện tại
	 *    - paymentMethod và transactionId
	 * 5. Lưu cả payment và order vào database
	 * 
	 * Hàm này được gọi khi:
	 * - Nhận callback từ VNPay (thanh toán online thành công)
	 * - Admin xác nhận thanh toán COD
	 * - Xác nhận chuyển khoản ngân hàng
	 */
	@Transactional
	public Payment processPayment(Long paymentId) {
		// Bước 1: Lấy thông tin payment
		Payment payment = paymentRepository.findById(paymentId)
				.orElseThrow(() -> new RuntimeException("Payment not found"));

		// Bước 2: Kiểm tra payment chưa được xử lý
		if (!"PENDING".equals(payment.getStatus())) {
			throw new RuntimeException("Payment has already been processed");
		}

		// Bước 3: Cập nhật payment status
		payment.setStatus("COMPLETED");
		payment.setPaidAt(LocalDateTime.now());

		// Bước 4: Cập nhật đơn hàng
		OrderGift orderGift = payment.getOrderGift();
		orderGift.setStatus("PAID"); // Đơn hàng đã thanh toán
		orderGift.setPaidAt(LocalDateTime.now());
		orderGift.setPaymentMethod(payment.getPaymentMethod());
		orderGift.setTransactionId(payment.getTransactionId());

		orderGiftRepository.save(orderGift);

		return paymentRepository.save(payment);
	}

	/**
	 * Đánh dấu thanh toán thất bại
	 * 
	 * @param paymentId ID của payment
	 * @param reason Lý do thất bại (optional)
	 * @return Payment đã được cập nhật
	 * 
	 * Flow:
	 * 1. Lấy thông tin payment
	 * 2. Cập nhật payment status = FAILED
	 * 3. Cập nhật đơn hàng status = PAYMENT_FAILED
	 * 4. Lưu vào database
	 * 
	 * Hàm này được gọi khi:
	 * - VNPay trả về lỗi (không đủ tiền, hủy giao dịch, etc.)
	 * - Timeout thanh toán
	 * - Lỗi kỹ thuật trong quá trình thanh toán
	 * 
	 * LƯU Ý: Đơn hàng vẫn tồn tại, user có thể thử thanh toán lại
	 */
	@Transactional
	public Payment failPayment(Long paymentId, String reason) {
		Payment payment = paymentRepository.findById(paymentId)
				.orElseThrow(() -> new RuntimeException("Payment not found"));

		// Cập nhật payment status
		payment.setStatus("FAILED");

		// Cập nhật đơn hàng status
		OrderGift orderGift = payment.getOrderGift();
		orderGift.setStatus("PAYMENT_FAILED");
		orderGiftRepository.save(orderGift);

		return paymentRepository.save(payment);
	}

	/**
	 * Lấy thông tin payment theo ID
	 * 
	 * @param id ID của payment
	 * @return Payment
	 * @throws RuntimeException nếu không tìm thấy
	 */
	public Payment getPaymentById(Long id) {
		return paymentRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));
	}

	/**
	 * Lấy thông tin payment theo Order Gift ID
	 * 
	 * @param orderGiftId ID của đơn hàng
	 * @return Payment của đơn hàng
	 * @throws RuntimeException nếu không tìm thấy
	 * 
	 * Sử dụng để: Kiểm tra trạng thái thanh toán của một đơn hàng
	 */
	public Payment getPaymentByOrderGiftId(Long orderGiftId) {
		return paymentRepository.findByOrderGift_OrderGiftId(orderGiftId)
				.orElseThrow(() -> new RuntimeException("Payment not found for order gift id: " + orderGiftId));
	}

	/**
	 * Lấy thông tin payment theo Transaction ID
	 * 
	 * @param transactionId Mã giao dịch
	 * @return Payment
	 * @throws RuntimeException nếu không tìm thấy
	 * 
	 * Sử dụng để: Tra cứu giao dịch từ mã VNPay trả về
	 */
	public Payment getPaymentByTransactionId(String transactionId) {
		return paymentRepository.findByTransactionId(transactionId)
				.orElseThrow(() -> new RuntimeException("Payment not found with transaction id: " + transactionId));
	}

	/**
	 * Lấy danh sách tất cả payment
	 * 
	 * @return List<Payment>
	 * 
	 * Sử dụng cho: Admin xem tất cả giao dịch
	 */
	public List<Payment> getAllPayments() {
		return paymentRepository.findAll();
	}

	/**
	 * Lấy danh sách payment theo trạng thái
	 * 
	 * @param status Trạng thái (PENDING, COMPLETED, FAILED, REFUNDED)
	 * @return List<Payment> có trạng thái tương ứng
	 * 
	 * Sử dụng cho: Admin lọc giao dịch theo trạng thái
	 */
	public List<Payment> getPaymentsByStatus(String status) {
		return paymentRepository.findByStatus(status);
	}

	/**
	 * Hoàn tiền cho payment
	 * 
	 * @param paymentId ID của payment cần hoàn tiền
	 * @return Payment đã được cập nhật
	 * @throws RuntimeException nếu payment chưa COMPLETED
	 * 
	 * Flow:
	 * 1. Lấy thông tin payment
	 * 2. Kiểm tra payment đã COMPLETED (chỉ hoàn tiền cho giao dịch thành công)
	 * 3. Cập nhật payment status = REFUNDED
	 * 4. Cập nhật đơn hàng status = REFUNDED
	 * 5. Lưu vào database
	 * 
	 * LƯU Ý: 
	 * - Hàm này chỉ cập nhật trạng thái, không thực hiện hoàn tiền thật
	 * - Trong thực tế cần gọi API của VNPay/Bank để hoàn tiền
	 * - Cần kết hợp với OrderGiftService.cancelOrderGift() để hoàn lại stock
	 */
	@Transactional
	public Payment refundPayment(Long paymentId) {
		Payment payment = paymentRepository.findById(paymentId)
				.orElseThrow(() -> new RuntimeException("Payment not found"));

		// Chỉ hoàn tiền cho payment đã thành công
		if (!"COMPLETED".equals(payment.getStatus())) {
			throw new RuntimeException("Can only refund completed payments");
		}

		// Cập nhật payment status
		payment.setStatus("REFUNDED");

		// Cập nhật đơn hàng status
		OrderGift orderGift = payment.getOrderGift();
		orderGift.setStatus("REFUNDED");
		orderGiftRepository.save(orderGift);

		return paymentRepository.save(payment);
	}
}
