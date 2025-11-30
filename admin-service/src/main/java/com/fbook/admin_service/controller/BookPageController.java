package com.fbook.admin_service.controller;

import com.fbook.admin_service.model.Book;
import com.fbook.admin_service.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/books-page")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BookPageController {

    private final BookService bookService;

    // Trang danh sách sách
    @GetMapping
    public String listBooks(Model model) {
        model.addAttribute("books", bookService.findAll());
        return "books"; // trỏ tới books.html
    }

    // Trang thêm mới sách
    @GetMapping("/new")
    public String createBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("isEdit", false); // ← Thêm flag
        return "book-form";
    }

    // Trang sửa sách
    @GetMapping("/edit/{id}")
    public String editBookForm(@PathVariable Long id, Model model) {
        return bookService.findById(id)
                .map(book -> {
                    model.addAttribute("book", book);
                    model.addAttribute("isEdit", true); // ← Thêm flag
                    return "book-form";
                })
                .orElse("redirect:/books-page"); // ← Nếu không tìm thấy thì redirect
    }

    // Lưu sách (thêm hoặc sửa)
    @PostMapping("/save")
    public String saveBook(@ModelAttribute("book") Book book) {
        bookService.save(book);
        return "redirect:/books-page";
    }

    // Xóa sách
    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id) {
        bookService.deleteById(id);
        return "redirect:/books-page";
    }
}