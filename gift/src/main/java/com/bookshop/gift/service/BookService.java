package com.bookshop.gift.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bookshop.gift.entity.Book;
import com.bookshop.gift.repository.BookRepository;

@Service
public class BookService {

	private final BookRepository bookRepository;

	@Autowired
	public BookService(BookRepository bookRepository) {
		this.bookRepository = bookRepository;
	}

	public List<Book> getAllBooks() {
		return bookRepository.findAll();
	}

	public Book getBookById(Long id) {
		return bookRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
	}

	public List<Book> searchBooks(String title) {
		return bookRepository.findByTitleContainingIgnoreCase(title);
	}

	public List<Book> getBooksByCategory(String category) {
		return bookRepository.findByCategory(category);
	}
}




