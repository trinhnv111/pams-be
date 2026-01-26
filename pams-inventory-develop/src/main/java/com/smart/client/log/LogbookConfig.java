package com.smart.client.log;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.zalando.logbook.Sink;
import org.zalando.logbook.core.DefaultSink;
import org.zalando.logbook.json.JsonHttpLogFormatter;


@Configuration
@AllArgsConstructor
public class LogbookConfig {

    @Bean
    public Sink sink() {
        return new DefaultSink(new JsonHttpLogFormatter(), new CustomHttpLogWriter());
    }

}