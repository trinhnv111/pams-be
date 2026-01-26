package com.smart;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.apache.poi.util.IOUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "CBS - template", version = "1.0", description = "CBS - template"))
@EnableAspectJAutoProxy(proxyTargetClass = true)
@EnableCaching
@EnableScheduling
@EnableAsync
public class LogisticsAssetServiceApplication {
		public static void main(String[] args) {
			IOUtils.setByteArrayMaxOverride(300_000_000);
			SpringApplication.run(LogisticsAssetServiceApplication.class);
		}
	}
