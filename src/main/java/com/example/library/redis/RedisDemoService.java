package com.example.library.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis 五种基本数据结构演示（与业务缓存解耦，便于学习）
 */
@Service
@RequiredArgsConstructor
public class RedisDemoService {

    private final StringRedisTemplate redis;

    public Map<String, Object> runAllDemos() {
        Map<String, Object> result = new HashMap<>();
        result.put("string", demoString());
        result.put("hash", demoHash());
        result.put("list", demoList());
        result.put("set", demoSet());
        result.put("zset", demoZSet());
        return result;
    }

    /** String：简单 KV，可设过期 */
    private String demoString() {
        redis.opsForValue().set("demo:string:greeting", "Hello Redis", 60, TimeUnit.SECONDS);
        return redis.opsForValue().get("demo:string:greeting");
    }

    /** Hash：对象字段 */
    private Map<Object, Object> demoHash() {
        redis.opsForHash().put("demo:hash:user:1", "name", "张三");
        redis.opsForHash().put("demo:hash:user:1", "dept", "研发部");
        return redis.opsForHash().entries("demo:hash:user:1");
    }

    /** List：有序列表，可做简单队列 */
    private List<String> demoList() {
        redis.opsForList().rightPush("demo:list:logs", "borrow book 1");
        redis.opsForList().rightPush("demo:list:logs", "borrow book 2");
        return redis.opsForList().range("demo:list:logs", 0, -1);
    }

    /** Set：去重集合 */
    private Set<String> demoSet() {
        redis.opsForSet().add("demo:set:tags", "java", "spring", "redis", "java");
        return redis.opsForSet().members("demo:set:tags");
    }

    /** ZSet：带分数有序集合，适合排行榜 */
    private Set<String> demoZSet() {
        redis.opsForZSet().add("demo:zset:hot-books", "Spring Boot 实战", 100);
        redis.opsForZSet().add("demo:zset:hot-books", "Redis 设计与实现", 80);
        redis.opsForZSet().incrementScore("demo:zset:hot-books", "Spring Boot 实战", 5);
        return redis.opsForZSet().reverseRange("demo:zset:hot-books", 0, -1);
    }
}
