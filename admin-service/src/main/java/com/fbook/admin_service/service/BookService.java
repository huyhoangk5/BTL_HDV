package com.fbook.admin_service.service;

import com.fbook.admin_service.model.Book;
import com.fbook.admin_service.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;

    // Lấy tất cả sách
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    // Lấy sách theo id
    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id);
    }

    // Thêm mới hoặc update sách
    public Book save(Book book) {
        return bookRepository.save(book);
    }

    // Xóa sách theo id
    public void deleteById(Long id) {
        bookRepository.deleteById(id);
    }
}