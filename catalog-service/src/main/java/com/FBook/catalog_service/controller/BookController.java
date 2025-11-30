// Nguồn: BookController.java
package com.FBook.catalog_service.controller;

import com.FBook.catalog_service.dto.BookCreateDTO;
import com.FBook.catalog_service.dto.BookGettingDTO;
import com.FBook.catalog_service.dto.BookUpdatedDTO;
import com.FBook.catalog_service.entity.Book;
import com.FBook.catalog_service.service.BookService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/catalog")
// CORS handled by Gateway
public class BookController {
    @Autowired
    private BookService bookService;

    @PostMapping("/add")
    public ResponseEntity<Book> createBook(@Valid @RequestBody BookCreateDTO dto) {
        // Nếu DTO hợp lệ, code sẽ chạy tiếp
        Book newBook = bookService.addBook(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(newBook);
    }

    @GetMapping("/books")
    public ResponseEntity<List<BookGettingDTO>> getAllBook(){
        List<BookGettingDTO> books = bookService.getAllBook();
        return ResponseEntity.ok(books);
    }

    @PutMapping("/book/{bookId}/decrease")
    public ResponseEntity<Void> decreaseStock(@PathVariable Long bookId,
                                              @RequestParam int quantity) {
        bookService.decreaseStock(bookId, quantity);
        return ResponseEntity.noContent().build();
    }

    //Lấy sách theo id
    @GetMapping("/book/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        return bookService.getBookById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    //Lấy sách theo thể loại
    @GetMapping("/books/category")
    public ResponseEntity<List<Book>> getBooksByCategory(@RequestParam String type){
        return ResponseEntity.ok(bookService.getBooksByCategory(type));
    }

    //Lấy danh mục trong db
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        List<String> categories = bookService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    // Tìm kiếm sách
    @GetMapping("/search")
    public List<Book> getBooks(
            @RequestParam(required = false) String category,
            @RequestParam(required = false, name = "search") String keyword
    ) {
        return bookService.findBooks(category, keyword);
    }

    /**
     * Cách gọi: /api/books/top?limit=5
     */
    @GetMapping("/books/top")
    public ResponseEntity<List<Book>> getTopBooks(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {

        List<Book> books = bookService.findTopBooks(limit);
        return ResponseEntity.ok(books);
    }

    @PutMapping("/books/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Long id, @RequestBody BookUpdatedDTO updatedBook) {
        return bookService.putBook(id, updatedBook).map(
                saveBook-> ResponseEntity.ok(saveBook)).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}