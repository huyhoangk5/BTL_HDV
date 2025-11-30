package com.bookshop.gift.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bookshop.gift.dto.ApiResponse;
import com.bookshop.gift.entity.Book;
import com.bookshop.gift.service.BookService;

@RestController
@RequestMapping("/api/books")
// CORS handled by Gateway
public class BookController {

	private final BookService bookService;

	@Autowired
	public BookController(BookService bookService) {
		this.bookService = bookService;
	}

	@GetMapping
	public ResponseEntity<ApiResponse<List<Book>>> getAllBooks() {
		List<Book> books = bookService.getAllBooks();
		return ResponseEntity.ok(ApiResponse.success(books));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<Book>> getBookById(@PathVariable Long id) {
		try {
			Book book = bookService.getBookById(id);
			return ResponseEntity.ok(ApiResponse.success(book));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(e.getMessage()));
		}
	}

	@GetMapping("/search")
	public ResponseEntity<ApiResponse<List<Book>>> searchBooks(@RequestParam String title) {
		List<Book> books = bookService.searchBooks(title);
		return ResponseEntity.ok(ApiResponse.success(books));
	}

	@GetMapping("/category/{category}")
	public ResponseEntity<ApiResponse<List<Book>>> getBooksByCategory(@PathVariable String category) {
		List<Book> books = bookService.getBooksByCategory(category);
		return ResponseEntity.ok(ApiResponse.success(books));
	}
}




