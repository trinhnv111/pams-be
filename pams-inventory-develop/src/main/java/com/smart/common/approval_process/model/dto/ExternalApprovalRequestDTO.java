package com.smart.common.approval_process.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.smart.client.validate.constraint.TrimToNullString;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExternalApprovalRequestDTO {

    @NotNull
    private Long refId;

    @NotNull
    private Long refType;

    private List<String> listApprover;

    @JsonDeserialize(using = TrimToNullString.class)
    private String comment;

    List<ExternalApprovalBase64FileUploadDTO> files;
}
