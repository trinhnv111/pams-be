package com.smart.inventory.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@NoArgsConstructor
@ConfigurationProperties(prefix = "file", ignoreUnknownFields = true, ignoreInvalidFields = true)
@Component
public class FileStorageProperties {
	private String tempExportExcel;
}
