package com.epam.ecommerce.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceLoggingAspect {
    private static final Logger logger = LoggerFactory.getLogger(ServiceLoggingAspect.class);

    @Around("execution(public * com.epam.ecommerce.service..*(..))")
    public Object logServiceExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            // Centralized timing avoids repetitive logging code and never logs request arguments or passwords.
            long elapsedMillis = (System.nanoTime() - startTime) / 1_000_000;
            logger.debug("{} completed in {} ms", joinPoint.getSignature().toShortString(), elapsedMillis);
        }
    }
}
