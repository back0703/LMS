package com.example.lms.repository;

import com.example.lms.entity.Book;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface BookRepository extends CrudRepository<Book, Integer> {
    List<Book> findByCategory(String category);
    List<Book> findByStatus(Integer status);
    List<Book> findByBookNameContaining(String keyword);
}