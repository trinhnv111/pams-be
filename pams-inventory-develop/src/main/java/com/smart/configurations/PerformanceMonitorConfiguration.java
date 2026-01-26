package com.smart.configurations;

import com.smart.component.MyPerformanceMonitorInterceptor;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.aop.Advisor;
import org.springframework.aop.aspectj.AspectJExpressionPointcut;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(value = "time.monitor.enabled", havingValue = "true", matchIfMissing = true)
@Aspect
public class PerformanceMonitorConfiguration {
    @Pointcut("within(@org.springframework.stereotype.Service *) || within(@org.springframework.web.bind.annotation.RestController *)")
    private void monitorServiceMethods() {
        // Do nothing
    }

    @Bean
    public MyPerformanceMonitorInterceptor performanceMonitorInterceptor() {
        return new MyPerformanceMonitorInterceptor(false);
    }

    @Bean
    public Advisor performanceMonitorAdvisor() {
        AspectJExpressionPointcut pointcut = new AspectJExpressionPointcut();
        pointcut.setExpression("com.smart.configurations.PerformanceMonitorConfiguration.monitorServiceMethods()");
        return new DefaultPointcutAdvisor(pointcut, performanceMonitorInterceptor());
    }
}
