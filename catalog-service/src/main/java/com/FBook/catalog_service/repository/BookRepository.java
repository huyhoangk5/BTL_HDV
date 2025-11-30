// Nguồn: BookRepository.java
package com.FBook.catalog_service.repository;

import com.FBook.catalog_service.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByCategory(String category);
    List<Book> findByTitleContainingIgnoreCase(String keyword);
    List<Book> findByCategoryAndTitleContainingIgnoreCase(String category, String keyword);

    @Query("SELECT DISTINCT b.category FROM Book b WHERE b.category IS NOT NULL AND b.category != ''")
    List<String> findDistinctCategories();
}