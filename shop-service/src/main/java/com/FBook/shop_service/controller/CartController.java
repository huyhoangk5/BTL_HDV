package com.FBook.shop_service.controller;

import com.FBook.shop_service.dto.OrderDTO;
import com.FBook.shop_service.entity.Order;
import com.FBook.shop_service.entity.OrderItem;
import com.FBook.shop_service.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Lấy tất cả giỏ hàng (status = CART) của user, kèm thông tin sách
    @GetMapping("/user/{userId}/orders")
    public ResponseEntity<List<OrderDTO>> getOrdersByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getOrdersByUser(userId));
    }

    @PostMapping("/add")
    public ResponseEntity<Order> addToCart(@RequestParam Long userId,
                                           @RequestParam Long bookId,
                                           @RequestParam Integer quantity) {
        Order cart = cartService.addToCart(userId, bookId, quantity);
        return ResponseEntity.ok(cart);
    }


    // Cập nhật số lượng sản phẩm trong giỏ
    @PutMapping("/{orderId}/update/{orderItemId}")
    public ResponseEntity<Void> updateItemQuantity(
            @PathVariable Long orderId,
            @PathVariable Long orderItemId,
            @RequestParam int quantity) {
        cartService.updateItemQuantity(orderId, orderItemId, quantity);
        return ResponseEntity.noContent().build();
    }

    // Xóa một item trong giỏ hàng
    @DeleteMapping("/{orderId}/delete/{orderItemId}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long orderId,
            @PathVariable Long orderItemId) {
        cartService.deleteItem(orderId, orderItemId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/checkout")
    public ResponseEntity<Order> checkout(@RequestParam Long userId) {
        Order order = cartService.checkout(userId);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<OrderDTO> getOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(cartService.getOrderWithBookInfo(orderId));
    }
}
