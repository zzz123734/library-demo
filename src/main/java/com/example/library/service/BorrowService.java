package com.example.library.service;

import com.example.library.common.BusinessException;
import com.example.library.entity.BorrowRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 借阅编排：先加分布式锁，再进入事务方法，最后在事务提交后释放锁
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BorrowService {

    private static final String LOCK_PREFIX = "lock:borrow:book:";

    private final BorrowTransactionalService borrowTransactionalService;
    private final RedissonClient redissonClient;

    public BorrowRecord borrow(Long userId, Long bookId) {
        RLock lock = redissonClient.getLock(LOCK_PREFIX + bookId);
        boolean locked = false;
        try {
            locked = lock.tryLock(3, 30, TimeUnit.SECONDS);
            if (!locked) {
                throw new BusinessException("系统繁忙，请稍后重试");
            }
            return borrowTransactionalService.borrowInTransaction(userId, bookId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("获取锁被中断");
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}