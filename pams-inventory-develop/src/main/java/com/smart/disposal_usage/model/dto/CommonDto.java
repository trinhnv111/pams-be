package com.smart.disposal_usage.model.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CommonDto {
    private Integer id;
    private String commonType;
    private String commonCode;
    private String commonName;
    private Integer commonGroup;
    private String description;
    private String createdBy;
    private LocalDateTime createdDTG;
    private String updatedBy;
    private LocalDateTime updatedDTG;

}