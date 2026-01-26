package com.smart.configurations;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.http11.AbstractHttp11Protocol;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import com.smart.client.i18n.LanguageResolver;
import com.smart.component.AuditorAwareImpl;
import com.smart.component.MdcDecorator;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

@Configuration
@RequiredArgsConstructor
@EnableAsync
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class WebMvcConfiguration implements WebMvcConfigurer {
    private final HttpMonitoringInterceptor httpMonitoringInterceptor;
    private final AuditorAwareImpl auditorAware;

    @Bean
    public LocaleResolver localeResolver() {
        return new LanguageResolver();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(httpMonitoringInterceptor);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry
                .addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedHeaders("*")
                .allowedMethods("*")
                .allowCredentials(true);
    }

    @Bean
    public AuditorAware<String> auditorAware() {
        return auditorAware;
    }

    @Bean(name = "asyncExecutor")
    public TaskExecutor asyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(100);
        executor.setMaxPoolSize(100);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("Executor-Async-Thread-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(10);
        executor.setTaskDecorator(new MdcDecorator());
        executor.initialize();
        return executor;
    }

    @Bean(name = "virtualThreadCustom")
    public ExecutorService virtualThreadCustom() {
        ThreadFactory factory = Thread.ofVirtual().name("Virtual-Thread-", 0L).factory();
        return Executors.newThreadPerTaskExecutor(factory);
    }

    @Bean
    public Counter oracleDBErrorMonitoring(MeterRegistry meterRegistry) {
        return Counter.builder("oracleDBErrorMonitoring")
                .description("Number of times OracleDB Error")
                .register(meterRegistry);
    }

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> customizer() {
        return factory -> factory.addConnectorCustomizers(connector -> {
            if (connector.getProtocolHandler() instanceof AbstractHttp11Protocol<?> protocolHandler) {
                protocolHandler.setMaxSwallowSize(100 * 1024 * 1024);  // 100MB
                protocolHandler.setMaxSavePostSize(100 * 1024 * 1024);
                connector.setMaxPostSize(100 * 1024 * 1024); // 100MB
            }
        });
    }

}
