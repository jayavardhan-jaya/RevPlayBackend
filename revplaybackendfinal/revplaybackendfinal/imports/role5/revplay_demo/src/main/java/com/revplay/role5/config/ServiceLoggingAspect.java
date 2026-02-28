package com.revplay.role5.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Lightweight AOP logging for service methods to keep controllers thin and provide traceability.
 */
@Slf4j
@Aspect
@Component
public class ServiceLoggingAspect {

    @Around("execution(* com.revplay.role5.service..*(..))")
    public Object logServiceCall(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long elapsed = System.currentTimeMillis() - start;
            log.debug("Service {} completed in {} ms", method, elapsed);
            return result;
        } catch (Throwable ex) {
            long elapsed = System.currentTimeMillis() - start;
            log.error("Service {} failed in {} ms: {}", method, elapsed, ex.getMessage());
            throw ex;
        }
    }
}
