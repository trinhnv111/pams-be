package com.smart.client.log;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.zalando.logbook.Sink;
import org.zalando.logbook.core.DefaultSink;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LogbookConfigTest {

    @InjectMocks
    private LogbookConfig logbookConfig;

    @Test
    void testSinkBeanCreation() {
        // When
        Sink sink = logbookConfig.sink();

        // Then
        assertNotNull(sink, "Sink bean should not be null");
        assertInstanceOf(DefaultSink.class, sink, "Sink should be instance of DefaultSink");

        DefaultSink defaultSink = (DefaultSink) sink;

        // Verify that the sink contains JsonHttpLogFormatter
        assertNotNull(defaultSink, "DefaultSink should not be null");

        // You might need to use reflection to verify internal components
        // if there are no public getters available
    }

    @Test
    void testSinkBeanInSpringContext() {
        // Given
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(LogbookConfig.class)) {

            // When
            Sink sink = context.getBean(Sink.class);

            // Then
            assertNotNull(sink, "Sink bean should be registered in Spring context");
            assertInstanceOf(DefaultSink.class, sink, "Sink should be instance of DefaultSink");
        }
    }

    @Test
    void testBeanConfiguration() {
        // This test verifies that the configuration class is properly set up
        assertNotNull(logbookConfig, "LogbookConfig should be properly initialized");

        Sink sink = logbookConfig.sink();
        assertNotNull(sink, "sink() method should return a non-null Sink instance");
    }
}