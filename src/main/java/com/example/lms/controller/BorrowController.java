package com.example.lms.controller;

import com.example.lms.entity.Book;
import com.example.lms.entity.BorrowRecord;
import com.example.lms.entity.User;
import com.example.lms.repository.BookRepository;
import com.example.lms.repository.BorrowRecordRepository;
import com.example.lms.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/borrow")
@CrossOrigin
public class BorrowController {

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/borrowBook")
    public Map<String, Object> borrowBook(@RequestParam Integer userId,
                                          @RequestParam Integer bookId,
                                          @RequestParam(defaultValue = "30") Integer days) {
        Map<String, Object> result = new HashMap<>();
        User user = userRepository.findById(userId).orElse(null);
        if (user == null || user.getStatus() == 0) {
            result.put("success", false);
            result.put("message", "用户不存在或已被禁用");
            return result;
        }
        Book book = bookRepository.findById(bookId).orElse(null);
        if (book == null || book.getStatus() == 0) {
            result.put("success", false);
            result.put("message", "图书不存在或已下架");
            return result;
        }
        if (book.getStock() < 1) {
            result.put("success", false);
            result.put("message", "库存不足");
            return result;
        }

        // 防止重复借阅同一本未还的书
        List<BorrowRecord> list = borrowRecordRepository.findByUser_UserIdAndStatus(userId, 0);
        for (BorrowRecord r : list) {
            if (r.getBook().getBookId().equals(bookId)) {
                result.put("success", false);
                result.put("message", "您已借阅该书，请先归还");
                return result;
            }
        }

        BorrowRecord record = new BorrowRecord();
        record.setUser(user);
        record.setBook(book);
        record.setDueTime(LocalDateTime.now().plusDays(days));
        record.setStatus(0);

        book.setStock(book.getStock() - 1);
        bookRepository.save(book);
        borrowRecordRepository.save(record);

        result.put("success", true);
        result.put("message", "借阅成功，应还日期：" + record.getDueTime());
        result.put("recordId", record.getRecordId());
        return result;
    }

    @PostMapping("/returnBook")
    public Map<String, Object> returnBook(@RequestParam Integer recordId) {
        Map<String, Object> result = new HashMap<>();
        BorrowRecord record = borrowRecordRepository.findById(recordId).orElse(null);
        if (record == null) {
            result.put("success", false);
            result.put("message", "借阅记录不存在");
            return result;
        }
        if (record.getStatus() == 1) {
            result.put("success", false);
            result.put("message", "该书已归还，请勿重复操作");
            return result;
        }

        record.setReturnTime(LocalDateTime.now());
        if (record.getReturnTime().isAfter(record.getDueTime())) {
            record.setStatus(2); // 逾期
        } else {
            record.setStatus(1); // 正常
        }

        Book book = record.getBook();
        book.setStock(book.getStock() + 1);
        bookRepository.save(book);
        borrowRecordRepository.save(record);

        result.put("success", true);
        result.put("message", record.getStatus() == 2 ? "归还成功（逾期）" : "归还成功");
        return result;
    }

    @GetMapping("/user/{userId}")
    public List<BorrowRecord> getUserRecords(@PathVariable Integer userId) {
        return borrowRecordRepository.findByUser_UserId(userId);
    }

    @GetMapping("/book/{bookId}")
    public List<BorrowRecord> getBookRecords(@PathVariable Integer bookId) {
        return borrowRecordRepository.findByBook_BookId(bookId);
    }

    @GetMapping("/status/{userId}/{status}")
    public List<BorrowRecord> getByStatus(@PathVariable Integer userId,
                                          @PathVariable Integer status) {
        return borrowRecordRepository.findByUser_UserIdAndStatus(userId, status);
    }
}
