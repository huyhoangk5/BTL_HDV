package com.FBook.catalog_service.service;

import com.FBook.catalog_service.dto.BookCreateDTO;
import com.FBook.catalog_service.dto.BookGettingDTO;
import com.FBook.catalog_service.dto.BookUpdatedDTO;
import com.FBook.catalog_service.entity.Book;
import com.FBook.catalog_service.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookService {
    @Autowired
    private BookRepository bookRepository;

    public Book addBook(BookCreateDTO dto) {
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setCategory(dto.getCategory());
        book.setStock(dto.getStock());
        book.setPrice(dto.getPrice());
        book.setDescription(dto.getDescription());
        book.setCoverImageUrl(dto.getCoverImageUrl());

        // Set giá trị mặc định cho sách mới
        book.setRating(BigDecimal.ZERO); // Hoặc new BigDecimal("0.0")

        return bookRepository.save(book);
    }

    public List<BookGettingDTO> getAllBook(){

        return bookRepository.findAll().stream().map(
                book-> new BookGettingDTO(
                        book.getBookId(),
                        book.getTitle(),
                        book.getAuthor(),
                        book.getCategory(),
                        book.getPrice(),
                        book.getStock(),
                        book.getDescription(),
                        book.getCoverImageUrl(),
                        book.getRating()
                )).collect(Collectors.toList());
    }

    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    public void decreaseStock(Long bookId, int quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        if (book.getStock() < quantity) {
            throw new IllegalArgumentException("Not enough stock");
        }
        book.setStock(book.getStock() - quantity);
        bookRepository.save(book);
    }


    // --- THAY THẾ CÁC HÀM TÌM KIẾM CŨ BẰNG HÀM NÀY ---
    public List<Book> findBooks(String category, String keyword) {
        if (keyword != null && !keyword.isEmpty()) {
            if (category != null && !category.isEmpty()) {
                // 1. Tìm theo cả category và keyword
                return bookRepository.findByCategoryAndTitleContainingIgnoreCase(category, keyword);
            }
            // 2. Chỉ tìm theo keyword
            return bookRepository.findByTitleContainingIgnoreCase(keyword);
        }
        if (category != null && !category.isEmpty()) {
            // 3. Chỉ tìm theo category
            return bookRepository.findByCategory(category);
        }
        // 4. Không có filter -> trả về tất cả
        return bookRepository.findAll();
    }

    public Optional<Book> putBook(Long id, BookUpdatedDTO updatedBook){
        return getBookById(id).map(oldBook -> {
            oldBook.setTitle(updatedBook.getTitle());
            oldBook.setAuthor(updatedBook.getAuthor());
            oldBook.setCategory(updatedBook.getCategory());
            oldBook.setPrice(updatedBook.getPrice());
            oldBook.setStock(updatedBook.getStock());
            oldBook.setDescription(updatedBook.getDescription());
            oldBook.setCoverImageUrl(updatedBook.getCoverImageUrl());
            oldBook.setRating(updatedBook.getRating());
            return bookRepository.save(oldBook);
        });
    }

    //Lấy sách theo danh mục
    public List<Book> getBooksByCategory(String categoryType){
        return bookRepository.findByCategory(categoryType);
    }

    //Lấy danh mục có trong db
    public List<String> getAllCategories() {
        return bookRepository.findDistinctCategories();
    }

    public List<Book> findTopBooks(int limit) {
        // Tạo Pageable: page = 0, size = limit
        Pageable pageable = PageRequest.of(0, limit);

        // Lấy Page<Book> rồi chuyển thành List<Book>
        return bookRepository.findAll(pageable).getContent();
    }

    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }
}