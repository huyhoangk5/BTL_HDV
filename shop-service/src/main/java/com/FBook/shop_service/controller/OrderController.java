package com.FBook.shop_service.controller;

import com.FBook.shop_service.entity.Order;
import com.FBook.shop_service.service.ShopService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final ShopService shopService;

    public OrderController(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(shopService.getOrder(id));
    }

    @PostMapping("/{id}/pending")
    public ResponseEntity<Order> markPending(@PathVariable Long id) {
        return ResponseEntity.ok(shopService.markPending(id));
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<Order> confirmPayment(@PathVariable Long id) {
        return ResponseEntity.ok(shopService.confirmPayment(id));
    }

}

