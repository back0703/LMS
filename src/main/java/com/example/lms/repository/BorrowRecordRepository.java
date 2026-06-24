package com.example.lms.repository;

import com.example.lms.entity.BorrowRecord;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface BorrowRecordRepository extends CrudRepository<BorrowRecord, Integer> {
    List<BorrowRecord> findByUser_UserId(Integer userId);
    List<BorrowRecord> findByBook_BookId(Integer bookId);
    List<BorrowRecord> findByUser_UserIdAndStatus(Integer userId, Integer status);
}
