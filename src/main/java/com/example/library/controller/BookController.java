package com.example.library.controller;

import com.example.library.common.BusinessException;
import com.example.library.common.Result;
import com.example.library.dto.BorrowRequest;
import com.example.library.entity.Book;
import com.example.library.entity.BorrowRecord;
import com.example.library.interceptor.AuthInterceptor;
import com.example.library.service.BookService;
import com.example.library.service.BorrowService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * MVC 层：接收 HTTP 请求，依赖注入 Service，返回 JSON
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final BorrowService borrowService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    @GetMapping("/books")
    public Result<List<Book>> listBooks() {
        return Result.ok(bookService.listAll());
    }

    @GetMapping("/books/{id}")
    public Result<Book> getBook(@PathVariable Long id) {
        return Result.ok(bookService.getById(id));
    }

    @PostMapping("/borrow")
    public Result<BorrowRecord> borrow(@Valid @RequestBody BorrowRequest request,
                                       HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute(AuthInterceptor.ATTR_USER_ID);
        if (userId == null) {
            throw new BusinessException("用户未认证");
        }
        return Result.ok(borrowService.borrow(userId, request.getBookId()));
    }
}
