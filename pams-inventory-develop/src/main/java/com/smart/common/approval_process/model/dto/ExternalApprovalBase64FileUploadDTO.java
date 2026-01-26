package com.smart.common.approval_process.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExternalApprovalBase64FileUploadDTO {
    private String fileName;
    private String contentType;
    private String base64FileContent;
    private Boolean other;
}
