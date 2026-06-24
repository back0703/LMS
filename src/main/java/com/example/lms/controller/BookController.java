package com.example.lms.controller;

import com.example.lms.entity.Book;
import com.example.lms.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/book")
@CrossOrigin
public class BookController {

    @Autowired
    private BookRepository bookRepository;

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Book book) {
        Map<String, Object> result = new HashMap<>();
        if (book.getBookName() == null || book.getBookName().trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "书名不能为空");
            return result;
        }
        book.setStatus(1);
        bookRepository.save(book);
        result.put("success", true);
        result.put("message", "图书添加成功，ID：" + book.getBookId());
        return result;
    }

    @GetMapping("/all")
    public Iterable<Book> all() {
        return bookRepository.findAll();
    }

    @GetMapping("/{id}")
    public Book get(@PathVariable Integer id) {
        return bookRepository.findById(id).orElse(null);
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Book book) {
        Map<String, Object> result = new HashMap<>();
        Book exist = bookRepository.findById(book.getBookId()).orElse(null);
        if (exist == null) {
            result.put("success", false);
            result.put("message", "图书不存在");
            return result;
        }
        if (book.getBookName() != null) exist.setBookName(book.getBookName());
        if (book.getAuthor() != null) exist.setAuthor(book.getAuthor());
        if (book.getIsbn() != null) exist.setIsbn(book.getIsbn());
        if (book.getDescription() != null) exist.setDescription(book.getDescription());
        if (book.getPrice() != null) exist.setPrice(book.getPrice());
        if (book.getStock() != null) exist.setStock(book.getStock());
        if (book.getCategory() != null) exist.setCategory(book.getCategory());
        bookRepository.save(exist);
        result.put("success", true);
        result.put("message", "修改成功");
        return result;
    }

    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestParam Integer bookId) {
        Map<String, Object> result = new HashMap<>();
        if (!bookRepository.existsById(bookId)) {
            result.put("success", false);
            result.put("message", "图书不存在");
            return result;
        }
        bookRepository.deleteById(bookId);
        result.put("success", true);
        result.put("message", "删除成功");
        return result;
    }

    @PostMapping("/publish")
    public Map<String, Object> publish(@RequestParam Integer bookId) {
        return setStatus(bookId, 1);
    }

    @PostMapping("/unpublish")
    public Map<String, Object> unpublish(@RequestParam Integer bookId) {
        return setStatus(bookId, 0);
    }

    private Map<String, Object> setStatus(Integer bookId, int status) {
        Map<String, Object> result = new HashMap<>();
        Book book = bookRepository.findById(bookId).orElse(null);
        if (book == null) {
            result.put("success", false);
            result.put("message", "图书不存在");
            return result;
        }
        book.setStatus(status);
        bookRepository.save(book);
        result.put("success", true);
        result.put("message", status == 1 ? "已上架" : "已下架");
        return result;
    }

    @GetMapping("/category/{category}")
    public List<Book> byCategory(@PathVariable String category) {
        return bookRepository.findByCategory(category);
    }

    @GetMapping("/search")
    public List<Book> search(@RequestParam String keyword) {
        return bookRepository.findByBookNameContaining(keyword);
    }
}
