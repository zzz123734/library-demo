package com.example.library.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * AOP 示例：环绕通知记录 Service 层方法耗时
 */
@Slf4j
@Aspect
@Component
public class LogAspect {

    @Pointcut("execution(* com.example.library.service..*(..))")
    public void serviceLayer() {
    }

    @Around("serviceLayer()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        log.info("[AOP] 进入方法: {}", method);
        try {
            Object result = joinPoint.proceed();
            log.info("[AOP] 方法完成: {} 耗时 {}ms", method, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable ex) {
            log.warn("[AOP] 方法异常: {} 耗时 {}ms 原因: {}", method,
                    System.currentTimeMillis() - start, ex.getMessage());
            throw ex;
        }
    }
}
