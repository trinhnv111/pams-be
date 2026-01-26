package com.smart.component;

import lombok.extern.slf4j.Slf4j;
import jakarta.validation.constraints.NotNull;
import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;

import java.util.Map;

@Slf4j
public class MdcDecorator implements TaskDecorator {

    @NotNull
    @Override
    public Runnable decorate(@NotNull Runnable runnable) {
        Map<String, String> contextMap = MDC.getCopyOfContextMap();
        log.info("Saving information from MDC ThreadContext Log4j2 for async thread...");
        return () -> {
            try {
                MDC.setContextMap(contextMap);
                log.info("Restoring information from MDC ThreadContext Log4j2 for async thread...");
                runnable.run();
            } finally {
                MDC.clear();
            }
        };
    }
}
