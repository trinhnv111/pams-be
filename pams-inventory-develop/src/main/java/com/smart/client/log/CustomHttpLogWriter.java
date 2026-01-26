package com.smart.client.log;

import com.smart.client.utils.Const;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.lang.NonNull;
import org.zalando.logbook.Correlation;
import org.zalando.logbook.HttpLogWriter;
import org.zalando.logbook.Precorrelation;

@Slf4j
public class CustomHttpLogWriter implements HttpLogWriter {
    @Override
    public void write(Precorrelation precorrelation, @NonNull String request) {
        log.info("input {} {}", precorrelation.getId(), request);
    }

    @Override
    public void write(Correlation correlation, @NonNull String response) {
        var duration = StringUtils.EMPTY;
        String id = correlation.getId();
        try {
            duration = String.valueOf(correlation.getDuration().toMillis());
            MDC.put(Const.HttpMonitoringInterceptor.DURATION, duration);
        } catch (Exception e) {
            log.error("[ERROR] getDuration {}", id);
        }
        log.info("output {} {} and duration {}", id, response, duration);
        MDC.remove(Const.HttpMonitoringInterceptor.DURATION);
    }
}
