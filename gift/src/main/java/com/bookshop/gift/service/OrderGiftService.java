package com.bookshop.gift.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookshop.gift.dto.CreateOrderGiftRequest;
import com.bookshop.gift.dto.OrderItemRequest;
import com.bookshop.gift.entity.Book;
import com.bookshop.gift.entity.GiftPackage;
import com.bookshop.gift.entity.OrderGift;
import com.bookshop.gift.entity.OrderGiftDetail;
import com.bookshop.gift.entity.User;
import com.bookshop.gift.repository.BookRepository;
import com.bookshop.gift.repository.GiftPackageRepository;
import com.bookshop.gift.repository.OrderGiftDetailRepository;
import com.bookshop.gift.repository.OrderGiftRepository;
import com.bookshop.gift.repository.UserRepository;

/**
 * Service xử lý logic nghiệp vụ liên quan đến đơn hàng quà tặng
 * 
 * Chức năng chính:
 * - Tạo đơn hàng mới (kiểm tra tồn kho, tính toán giá, cập nhật stock)
 * - Quản lý trạng thái đơn hàng
 * - Hủy đơn hàng (hoàn lại stock)
 * - Truy vấn đơn hàng theo nhiều tiêu chí
 */
@Service
public class OrderGiftService {

	private final OrderGiftRepository orderGiftRepository;
	private final OrderGiftDetailRepository orderGiftDetailRepository;
	private final BookRepository bookRepository;
	private final GiftPackageRepository giftPackageRepository;
	private final UserRepository userRepository;

	/**
	 * Constructor - Inject các repository cần thiết
	 */
	@Autowired
	public OrderGiftService(OrderGiftRepository orderGiftRepository,
			OrderGiftDetailRepository orderGiftDetailRepository, BookRepository bookRepository,
			GiftPackageRepository giftPackageRepository, UserRepository userRepository) {
		this.orderGiftRepository = orderGiftRepository;
		this.orderGiftDetailRepository = orderGiftDetailRepository;
		this.bookRepository = bookRepository;
		this.giftPackageRepository = giftPackageRepository;
		this.userRepository = userRepository;
	}

	/**
	 * Tạo đơn hàng quà tặng mới
	 * 
	 * @param request Thông tin đơn hàng từ client
	 * @return OrderGift đã được tạo và lưu vào database
	 * 
	 * Flow xử lý:
	 * 1. Validate user tồn tại
	 * 2. Tạo đối tượng OrderGift với thông tin cơ bản
	 * 3. Xử lý gift package (nếu có):
	 *    - Lấy thông tin gói quà
	 *    - Set phí gói quà (giftWrapFee)
	 * 4. Tính phí vận chuyển dựa trên phương thức giao hàng
	 * 5. Xử lý từng item trong đơn hàng:
	 *    - Validate sách tồn tại
	 *    - Kiểm tra tồn kho (stock)
	 *    - Tính subtotal cho item
	 *    - Tạo OrderGiftDetail
	 *    - Trừ số lượng sách trong kho
	 * 6. Tính tổng tiền = subtotal + giftWrapFee + shippingFee
	 * 7. Lưu OrderGift và OrderGiftDetail vào database
	 * 8. Trả về đơn hàng đã tạo
	 * 
	 * @Transactional: Đảm bảo tất cả thao tác thành công hoặc rollback nếu có lỗi
	 */
	@Transactional
	public OrderGift createOrderGift(CreateOrderGiftRequest request) {
		// Bước 1: Lấy thông tin user
		User user = userRepository.findById(request.getUserId())
				.orElseThrow(() -> new RuntimeException("User not found"));

		// Bước 2: Tạo đối tượng OrderGift
		OrderGift orderGift = new OrderGift();
		orderGift.setUser(user);
		orderGift.setRecipientName(request.getRecipientName());
		orderGift.setRecipientPhone(request.getRecipientPhone());
		orderGift.setRecipientAddress(request.getRecipientAddress());
		orderGift.setMessage(request.getMessage());
		orderGift.setDeliveryDate(request.getDeliveryDate());
		orderGift.setDeliveryMethod(request.getDeliveryMethod());
		orderGift.setStatus("PENDING"); // Trạng thái ban đầu: Chờ xử lý
		orderGift.setCreateAt(LocalDateTime.now());

		// Bước 3: Xử lý gift package (nếu user chọn gói quà)
		if (request.getGiftPackageId() != null) {
			GiftPackage giftPackage = giftPackageRepository.findById(request.getGiftPackageId())
					.orElseThrow(() -> new RuntimeException("Gift package not found"));
			orderGift.setGiftPackage(giftPackage);
			orderGift.setGiftWrapFee(giftPackage.getPackageFee()); // Phí gói quà
		} else {
			orderGift.setGiftWrapFee(BigDecimal.ZERO); // Không chọn gói quà = 0đ
		}

		// Bước 4: Tính phí vận chuyển
		BigDecimal shippingFee = calculateShippingFee(request.getDeliveryMethod());
		orderGift.setShippingFee(shippingFee);

		// Bước 5: Xử lý từng sách trong đơn hàng
		BigDecimal subtotal = BigDecimal.ZERO;
		List<OrderGiftDetail> details = new ArrayList<>();

		for (OrderItemRequest item : request.getItems()) {
			// Lấy thông tin sách
			Book book = bookRepository.findById(item.getBookId())
					.orElseThrow(() -> new RuntimeException("Book not found with id: " + item.getBookId()));

			// Kiểm tra tồn kho
			if (book.getStock() < item.getQuantity()) {
				throw new RuntimeException("Insufficient stock for book: " + book.getTitle());
			}

			// Tính tiền cho item này
			BigDecimal itemSubtotal = book.getPrice().multiply(new BigDecimal(item.getQuantity()));
			subtotal = subtotal.add(itemSubtotal);

			// Tạo chi tiết đơn hàng
			OrderGiftDetail detail = new OrderGiftDetail();
			detail.setOrderGift(orderGift);
			detail.setBook(book);
			detail.setQuantity(item.getQuantity());
			detail.setPrice(book.getPrice()); // Lưu giá tại thời điểm đặt hàng
			detail.setSubtotal(itemSubtotal);
			details.add(detail);

			// Trừ số lượng sách trong kho
			book.setStock(book.getStock() - item.getQuantity());
			bookRepository.save(book);
		}

		// Bước 6: Tính tổng tiền đơn hàng
		BigDecimal totalAmount = subtotal.add(orderGift.getGiftWrapFee()).add(shippingFee);
		orderGift.setTotalAmount(totalAmount);

		// Bước 7: Lưu đơn hàng vào database
		OrderGift savedOrderGift = orderGiftRepository.save(orderGift);

		// Lưu chi tiết đơn hàng
		for (OrderGiftDetail detail : details) {
			detail.setOrderGift(savedOrderGift);
			orderGiftDetailRepository.save(detail);
		}

		return savedOrderGift;
	}

	/**
	 * Lấy thông tin chi tiết đơn hàng theo ID
	 * 
	 * @param id ID của đơn hàng
	 * @return OrderGift với đầy đủ thông tin (bao gồm details, user, giftPackage)
	 * @throws RuntimeException nếu không tìm thấy đơn hàng
	 */
	public OrderGift getOrderGiftById(Long id) {
		return orderGiftRepository.findByIdWithDetails(id)
				.orElseThrow(() -> new RuntimeException("Order gift not found with id: " + id));
	}

	/**
	 * Lấy danh sách tất cả đơn hàng
	 * 
	 * @return List<OrderGift> với đầy đủ thông tin
	 * 
	 * Sử dụng cho: Admin xem tất cả đơn hàng trong hệ thống
	 */
	public List<OrderGift> getAllOrderGifts() {
		return orderGiftRepository.findAllWithDetails();
	}

	/**
	 * Lấy danh sách đơn hàng của một user
	 * 
	 * @param userId ID của user
	 * @return List<OrderGift> sắp xếp theo thời gian tạo (mới nhất trước)
	 * 
	 * Sử dụng cho: User xem lịch sử đơn hàng của mình
	 */
	public List<OrderGift> getOrderGiftsByUserId(Long userId) {
		return orderGiftRepository.findByUserIdOrderByCreateAtDesc(userId);
	}

	/**
	 * Lấy danh sách đơn hàng theo trạng thái
	 * 
	 * @param status Trạng thái đơn hàng (PENDING, CONFIRMED, SHIPPING, DELIVERED, CANCELLED)
	 * @return List<OrderGift> có trạng thái tương ứng
	 * 
	 * Sử dụng cho: Admin lọc đơn hàng theo trạng thái để xử lý
	 */
	public List<OrderGift> getOrderGiftsByStatus(String status) {
		return orderGiftRepository.findByStatus(status);
	}

	/**
	 * Cập nhật trạng thái đơn hàng
	 * 
	 * @param id ID của đơn hàng
	 * @param status Trạng thái mới
	 * @return OrderGift đã được cập nhật
	 * 
	 * Flow:
	 * 1. Lấy đơn hàng theo ID
	 * 2. Cập nhật trạng thái
	 * 3. Nếu status = COMPLETED hoặc PAID, cập nhật paidAt
	 * 4. Lưu vào database
	 * 
	 * Các trạng thái:
	 * - PENDING: Chờ xử lý (mới tạo)
	 * - CONFIRMED: Đã xác nhận (sau khi thanh toán)
	 * - SHIPPING: Đang giao hàng
	 * - DELIVERED: Đã giao hàng
	 * - CANCELLED: Đã hủy
	 */
	@Transactional
	public OrderGift updateOrderGiftStatus(Long id, String status) {
		OrderGift orderGift = getOrderGiftById(id);
		orderGift.setStatus(status);

		// Cập nhật thời gian thanh toán nếu đơn hoàn thành
		if ("COMPLETED".equals(status) || "PAID".equals(status)) {
			orderGift.setPaidAt(LocalDateTime.now());
		}

		return orderGiftRepository.save(orderGift);
	}

	/**
	 * Hủy đơn hàng
	 * 
	 * @param id ID của đơn hàng cần hủy
	 * @throws RuntimeException nếu đơn hàng đã hoàn thành hoặc đang giao
	 * 
	 * Flow:
	 * 1. Lấy thông tin đơn hàng
	 * 2. Kiểm tra trạng thái (không cho hủy nếu đã COMPLETED hoặc SHIPPED)
	 * 3. Hoàn lại số lượng sách vào kho (restore stock)
	 * 4. Cập nhật trạng thái đơn hàng = CANCELLED
	 * 5. Lưu vào database
	 * 
	 * LƯU Ý: Hàm này chỉ hủy đơn hàng, không xử lý hoàn tiền
	 * Hoàn tiền được xử lý ở PaymentService.refundPayment()
	 */
	@Transactional
	public void cancelOrderGift(Long id) {
		OrderGift orderGift = getOrderGiftById(id);

		// Kiểm tra trạng thái đơn hàng
		if ("COMPLETED".equals(orderGift.getStatus()) || "SHIPPED".equals(orderGift.getStatus())) {
			throw new RuntimeException("Cannot cancel order that is already completed or shipped");
		}

		// Hoàn lại số lượng sách vào kho
		List<OrderGiftDetail> details = orderGiftDetailRepository.findByOrderGift_OrderGiftId(id);
		for (OrderGiftDetail detail : details) {
			Book book = detail.getBook();
			book.setStock(book.getStock() + detail.getQuantity());
			bookRepository.save(book);
		}

		// Cập nhật trạng thái đơn hàng
		orderGift.setStatus("CANCELLED");
		orderGiftRepository.save(orderGift);
	}

	/**
	 * Tính phí vận chuyển dựa trên phương thức giao hàng
	 * 
	 * @param deliveryMethod Phương thức giao hàng
	 * @return BigDecimal phí vận chuyển
	 * 
	 * Bảng giá:
	 * - STANDARD (Tiêu chuẩn): 20,000đ (3-4 ngày)
	 * - EXPRESS (Nhanh): 30,000đ (1-2 ngày)
	 * - SAME_DAY (Hỏa tốc): 60,000đ (trong ngày)
	 * - Mặc định: 20,000đ
	 */
	private BigDecimal calculateShippingFee(String deliveryMethod) {
		return switch (deliveryMethod.toUpperCase()) {
		case "STANDARD" -> new BigDecimal("20000");  // Giao hàng tiêu chuẩn
		case "EXPRESS" -> new BigDecimal("30000");   // Giao hàng nhanh
		case "SAME_DAY" -> new BigDecimal("60000");  // Giao hàng hỏa tốc
		default -> new BigDecimal("20000");          // Mặc định
		};
	}
}
