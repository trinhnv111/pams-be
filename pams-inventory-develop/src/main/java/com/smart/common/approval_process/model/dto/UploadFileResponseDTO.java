package com.smart.common.approval_process.model.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadFileResponseDTO {
    private String fileId;
    private String fileName;
    private String transactionId;
}
