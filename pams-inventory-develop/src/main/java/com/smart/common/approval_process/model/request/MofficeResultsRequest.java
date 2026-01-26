package com.smart.common.approval_process.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MofficeResultsRequest {
    @NotNull
    private Long refId;
    @NotNull
    private Long refType;
    private String approveType;
    @NotNull
    private Long approveStatus;
    private String approver;
    private Date approvedDate;
    private String comment;
    private Long idMO;
}
