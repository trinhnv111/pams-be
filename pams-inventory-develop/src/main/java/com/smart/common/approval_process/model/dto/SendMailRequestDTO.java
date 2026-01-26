package com.smart.common.approval_process.model.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendMailRequestDTO {
    private String emailTemplateCode;
    private String toAddress;
    private String mailCC;
    private Params params;
    private List<UploadedFile> uploadedFilesId;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Params {
        private String Code;
        private String TransferBase;
        private String DCQuantityTransfer;
    }
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UploadedFile {
        private String fileId;
        private String fileName;
        private String transactionId;
    }
}
