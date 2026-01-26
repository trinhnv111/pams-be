package com.smart.common.approval_process.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CheckFileUploadExistsDTO {

    @NotBlank
    private String uploadedPath;
}
