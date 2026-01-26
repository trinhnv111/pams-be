package com.smart.common.approval_process.model.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.smart.client.validate.constraint.TrimToNullString;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MailRequestDTO {
    @JsonDeserialize(using = TrimToNullString.class)
    private String requestedRefId;

    @JsonDeserialize(using = TrimToNullString.class)
    private String link;

    @JsonDeserialize(using = TrimToNullString.class)
    private String emailTemplateCode;

    @JsonDeserialize(using = TrimToNullString.class)
    private String mailUser;

    @JsonDeserialize(using = TrimToNullString.class)
    private String mailPassword;

    @JsonDeserialize(using = TrimToNullString.class)
    private String toAddress;

    @JsonDeserialize(using = TrimToNullString.class)
    private String ccAddress;

    @JsonDeserialize(using = TrimToNullString.class)
    private String bccAddress;

    @JsonDeserialize(using = TrimToNullString.class)
    private String notiLink;

    @JsonDeserialize(using = TrimToNullString.class)
    private String subject;

    @JsonDeserialize(using = TrimToNullString.class)
    private String content;

    @JsonDeserialize(using = TrimToNullString.class)
    private String shortContent;

    @JsonDeserialize(using = TrimToNullString.class)
    private String image;

    private Map<String, String> params;

    private List<CentralizedEmailBase64FileDTO> base64files;

    private List<UploadFileResponseDTO> uploadedFilesId;
}
