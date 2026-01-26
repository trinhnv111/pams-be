package com.smart.component;

import com.smart.client.utils.Const;
import org.aopalliance.intercept.MethodInvocation;
import org.apache.commons.logging.Log;
import jakarta.validation.constraints.NotNull;
import org.slf4j.MDC;
import org.springframework.aop.interceptor.AbstractMonitoringInterceptor;
import org.springframework.stereotype.Component;

@Component
public class MyPerformanceMonitorInterceptor extends AbstractMonitoringInterceptor {

    public MyPerformanceMonitorInterceptor() {
    }

    public MyPerformanceMonitorInterceptor(boolean useDynamicLogger) {
        setUseDynamicLogger(useDynamicLogger);
    }

    @Override
    protected Object invokeUnderTrace(@NotNull MethodInvocation invocation, @NotNull Log log) throws Throwable {
        var clientMessageId = MDC.get(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID);

        String name = createInvocationTraceName(invocation);
        long start = System.currentTimeMillis();
        try {
            return invocation.proceed();
        } finally {
            long end = System.currentTimeMillis();
            long time = end - start;
            log.info(String.format("clientMessageId %s : Method %s execution: %d ms", clientMessageId, name, time));
            if (time > 5000) {
                log.warn(String.format("clientMessageId %s : Method %s execution longer than 5 seconds!", clientMessageId, name));
            }
        }
    }
}

