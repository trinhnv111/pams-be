package com.smart.component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
@Order()
public class AppEvent {

    @EventListener(ApplicationReadyEvent.class)
    public void startApp() {
        try {
            log.info("[AppEvent] start");
        } catch (Exception e) {
            log.error("[AppEvent startApp] has error {} {}", e, e.getMessage());
        }
    }
}
