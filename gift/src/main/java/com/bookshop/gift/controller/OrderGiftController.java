package com.bookshop.gift.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bookshop.gift.dto.ApiResponse;
import com.bookshop.gift.dto.CreateOrderGiftRequest;
import com.bookshop.gift.entity.OrderGift;
import com.bookshop.gift.service.OrderGiftService;

import jakarta.validation.Valid;

/**
 * Controller xử lý các API liên quan đến đơn hàng quà tặng
 * Endpoint: /api/order-gifts
 */
@RestController
@RequestMapping("/api/order-gifts")
// CORS handled by Gateway
public class OrderGiftController {

	private final OrderGiftService orderGiftService;

	/**
	 * Constructor - Inject OrderGiftService thông qua Dependency Injection
	 * @param orderGiftService Service xử lý logic nghiệp vụ của đơn hàng
	 */
	@Autowired
	public OrderGiftController(OrderGiftService orderGiftService) {
		this.orderGiftService = orderGiftService;
	}

	/**
	 * API tạo đơn hàng quà tặng mới
	 * Method: POST
	 * Endpoint: /api/order-gifts
	 * 
	 * @param request Thông tin đơn hàng từ client (userId, items, giftPackageId, recipient info, etc.)
	 * @return ResponseEntity chứa đơn hàng vừa tạo hoặc thông báo lỗi
	 * 
	 * Flow:
	 * 1. Nhận request từ client (đã được validate bởi @Valid)
	 * 2. Gọi service để tạo đơn hàng
	 * 3. Trả về HTTP 201 (CREATED) nếu thành công
	 * 4. Trả về HTTP 400 (BAD_REQUEST) nếu có lỗi
	 */
	@PostMapping
	public ResponseEntity<ApiResponse<OrderGift>> createOrderGift(@Valid @RequestBody CreateOrderGiftRequest request) {
		try {
			OrderGift orderGift = orderGiftService.createOrderGift(request);
			return ResponseEntity.status(HttpStatus.CREATED)
					.body(ApiResponse.success("Order gift created successfully", orderGift));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(e.getMessage()));
		}
	}

	/**
	 * API lấy thông tin chi tiết một đơn hàng theo ID
	 * Method: GET
	 * Endpoint: /api/order-gifts/{id}
	 * 
	 * @param id ID của đơn hàng cần lấy
	 * @return ResponseEntity chứa thông tin đơn hàng hoặc thông báo lỗi
	 * 
	 * Ví dụ: GET /api/order-gifts/1
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<OrderGift>> getOrderGiftById(@PathVariable Long id) {
		try {
			OrderGift orderGift = orderGiftService.getOrderGiftById(id);
			return ResponseEntity.ok(ApiResponse.success(orderGift));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(e.getMessage()));
		}
	}

	/**
	 * API lấy danh sách tất cả đơn hàng quà tặng
	 * Method: GET
	 * Endpoint: /api/order-gifts
	 * 
	 * @return ResponseEntity chứa danh sách tất cả đơn hàng
	 * 
	 * Sử dụng cho: Admin xem tất cả đơn hàng trong hệ thống
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<List<OrderGift>>> getAllOrderGifts() {
		List<OrderGift> orderGifts = orderGiftService.getAllOrderGifts();
		return ResponseEntity.ok(ApiResponse.success(orderGifts));
	}

	/**
	 * API lấy danh sách đơn hàng của một user cụ thể
	 * Method: GET
	 * Endpoint: /api/order-gifts/user/{userId}
	 * 
	 * @param userId ID của user cần xem đơn hàng
	 * @return ResponseEntity chứa danh sách đơn hàng của user
	 * 
	 * Ví dụ: GET /api/order-gifts/user/1
	 * Sử dụng cho: User xem lịch sử đơn hàng của mình
	 */
	@GetMapping("/user/{userId}")
	public ResponseEntity<ApiResponse<List<OrderGift>>> getOrderGiftsByUserId(@PathVariable Long userId) {
		List<OrderGift> orderGifts = orderGiftService.getOrderGiftsByUserId(userId);
		return ResponseEntity.ok(ApiResponse.success(orderGifts));
	}

	/**
	 * API lấy danh sách đơn hàng theo trạng thái
	 * Method: GET
	 * Endpoint: /api/order-gifts/status/{status}
	 * 
	 * @param status Trạng thái đơn hàng (PENDING, CONFIRMED, SHIPPING, DELIVERED, CANCELLED)
	 * @return ResponseEntity chứa danh sách đơn hàng có trạng thái tương ứng
	 * 
	 * Ví dụ: GET /api/order-gifts/status/PENDING
	 * Sử dụng cho: Admin lọc đơn hàng theo trạng thái
	 */
	@GetMapping("/status/{status}")
	public ResponseEntity<ApiResponse<List<OrderGift>>> getOrderGiftsByStatus(@PathVariable String status) {
		List<OrderGift> orderGifts = orderGiftService.getOrderGiftsByStatus(status);
		return ResponseEntity.ok(ApiResponse.success(orderGifts));
	}

	/**
	 * API cập nhật trạng thái đơn hàng
	 * Method: PATCH
	 * Endpoint: /api/order-gifts/{id}/status?status={newStatus}
	 * 
	 * @param id ID của đơn hàng cần cập nhật
	 * @param status Trạng thái mới (PENDING, CONFIRMED, SHIPPING, DELIVERED, CANCELLED)
	 * @return ResponseEntity chứa đơn hàng đã được cập nhật
	 * 
	 * Ví dụ: PATCH /api/order-gifts/1/status?status=CONFIRMED
	 * Sử dụng cho: Admin cập nhật trạng thái đơn hàng (xác nhận, giao hàng, hoàn thành)
	 */
	@PatchMapping("/{id}/status")
	public ResponseEntity<ApiResponse<OrderGift>> updateOrderGiftStatus(@PathVariable Long id,
			@RequestParam String status) {
		try {
			OrderGift orderGift = orderGiftService.updateOrderGiftStatus(id, status);
			return ResponseEntity.ok(ApiResponse.success("Order gift status updated successfully", orderGift));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(e.getMessage()));
		}
	}

	/**
	 * API hủy đơn hàng
	 * Method: DELETE
	 * Endpoint: /api/order-gifts/{id}
	 * 
	 * @param id ID của đơn hàng cần hủy
	 * @return ResponseEntity chứa thông báo thành công hoặc lỗi
	 * 
	 * Ví dụ: DELETE /api/order-gifts/1
	 * Sử dụng cho: User hoặc Admin hủy đơn hàng (chỉ hủy được khi đơn chưa xác nhận)
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> cancelOrderGift(@PathVariable Long id) {
		try {
			orderGiftService.cancelOrderGift(id);
			return ResponseEntity.ok(ApiResponse.success("Order gift cancelled successfully", null));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(e.getMessage()));
		}
	}
	
}
