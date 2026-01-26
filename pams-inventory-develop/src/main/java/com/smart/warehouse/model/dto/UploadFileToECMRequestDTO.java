package com.smart.warehouse.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UploadFileToECMRequestDTO {
    private Long refId;
    private Long refType;
    private String description;
    private String attachmentType;
    private String createdBy;
}
