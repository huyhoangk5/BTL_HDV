package com.FBook.shop_service.controller;

import lombok.Getter;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@CrossOrigin(origins = "*")
@RequestMapping("/front")
public class PageController {

    @GetMapping("/")
    public String home() {
        return "index"; // templates/index.html
    }

    @GetMapping("/books")
    public String books() {
        return "books"; // templates/books.html
    }

    // 1. Sửa đường dẫn thành "/front/detail"
    @GetMapping("/detail")
// 2. Sửa từ @PathVariable thành @RequestParam
    public String detail(@RequestParam("id") Long id) {
        // ... code của bạn để tìm sách theo id ...
        return "detail";
    }

    @GetMapping("/confirm")
    public String confirm(){
        return "confirm";
    }

    @GetMapping("/cart")
    public String cart(){
        return "cart";
    }

    @GetMapping("/category")
    public String category() {
        return "category";
    }

    @GetMapping("/gift")
    public String gift(){
        return "gift";
    }

    @GetMapping("/gift-orders")
    public String giftOrders(){
        return "gift-orders";
    }

    @GetMapping("/membership")
    public String membership(){
        return "membership";
    }

    @GetMapping("/login")
    public String login(){
        return "auth";  // Redirect to auth page
    }

    @GetMapping("/register")
    public String register(){
        return "auth";  // Redirect to auth page
    }

    @GetMapping("/auth")
    public String auth(){
        return "auth";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    @GetMapping("/profile")
    public String profile() {
        return "profile";
    }

    @GetMapping("*")
    public String error(){
        return "error";
    }

}

