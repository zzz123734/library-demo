package com.example.library.controller;

import com.example.library.common.Result;
import com.example.library.redis.RedisDemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/redis")
@RequiredArgsConstructor
public class RedisDemoController {

    private final RedisDemoService redisDemoService;

    @GetMapping("/demo")
    public Result<Map<String, Object>> demo() {
        return Result.ok(redisDemoService.runAllDemos());
    }
}
