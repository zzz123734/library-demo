package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.common.BusinessException;
import com.example.library.entity.Book;
import com.example.library.mapper.BookMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 图书服务 — 演示 Redis String 缓存（Cache-Aside）
 */
@Service
@RequiredArgsConstructor
public class BookService {

    private static final String BOOK_CACHE_KEY = "book:detail:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    private final BookMapper bookMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public List<Book> listAll() {
        return bookMapper.selectList(new LambdaQueryWrapper<Book>().orderByAsc(Book::getId));
    }

    public Book getById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("图书 ID 无效");
        }
        String cacheKey = BOOK_CACHE_KEY + id;
        String cached = stringRedisTemplate.opsForValue().get(cacheKey);
        if (StringUtils.hasText(cached)) {
            try {
                return objectMapper.readValue(cached, Book.class);
            } catch (JsonProcessingException e) {
                stringRedisTemplate.delete(cacheKey);
            }
        }

        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        try {
            stringRedisTemplate.opsForValue().set(
                    cacheKey, objectMapper.writeValueAsString(book), CACHE_TTL.toMinutes(), TimeUnit.MINUTES);
        } catch (JsonProcessingException ignored) {
            // 缓存失败不影响主流程
        }
        return book;
    }

    public void evictCache(Long bookId) {
        if (bookId != null) {
            stringRedisTemplate.delete(BOOK_CACHE_KEY + bookId);
        }
    }
}
