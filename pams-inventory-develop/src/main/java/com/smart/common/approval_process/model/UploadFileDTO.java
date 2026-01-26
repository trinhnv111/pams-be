package com.smart.common.approval_process.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UploadFileDTO {
    private String fileName;
    private String contentType;
    private byte[] arrayByte;
}
