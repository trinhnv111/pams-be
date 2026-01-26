package com.smart.client.validate.constraint;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class FlagDeleteAspect {
    @Around("@annotation(com.smart.client.validate.annotation.FlagDelete)")
    public Object handle(ProceedingJoinPoint joinPoint) throws Exception {
        return joinPoint.getThis();
    }
}
