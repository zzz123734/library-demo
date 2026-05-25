package com.example.library.service;

import com.example.library.common.BusinessException;
import com.example.library.dto.BorrowMessage;
import com.example.library.entity.Book;
import com.example.library.entity.BorrowRecord;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mq.BorrowMessageNotifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 借阅数据库事务（由 BorrowService 在持锁后调用，避免锁在事务提交前释放）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BorrowTransactionalService {

    private final BookMapper bookMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final BookService bookService;
    private final BorrowMessageNotifier borrowMessageNotifier;

    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord borrowInTransaction(Long userId, Long bookId) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        if (book.getStock() <= 0) {
            throw new BusinessException("库存不足");
        }

        int updated = bookMapper.decreaseStock(bookId);
        if (updated == 0) {
            throw new BusinessException("扣减库存失败，可能已被借完");
        }

        // 缓存双删：扣减库存后立即清除缓存，事务提交后再清除一次（防止并发读写入脏数据）
        try {
            bookService.evictCache(bookId);
        } catch (Exception e) {
            log.warn("清除图书缓存失败 bookId={}，不影响借阅事务", bookId, e);
        }

        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setStatus(1);
        borrowRecordMapper.insert(record);

        BorrowMessage message = new BorrowMessage(
                userId, bookId, book.getTitle(), record.getId());
        registerNotifyAfterCommit(message, bookId);

        log.info("借阅成功 userId={} bookId={} recordId={}", userId, bookId, record.getId());
        return record;
    }

    private void registerNotifyAfterCommit(BorrowMessage message, Long bookId) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    borrowMessageNotifier.send(message);
                    // 双删：事务提交后再次清除缓存
                    try {
                        bookService.evictCache(bookId);
                    } catch (Exception e) {
                        log.warn("事务提交后清除缓存失败 bookId={}", bookId, e);
                    }
                }
            });
        } else {
            borrowMessageNotifier.send(message);
            // 双删：无事务时也清除缓存
            try {
                bookService.evictCache(bookId);
            } catch (Exception e) {
                log.warn("清除缓存失败 bookId={}", bookId, e);
            }
        }
    }
}