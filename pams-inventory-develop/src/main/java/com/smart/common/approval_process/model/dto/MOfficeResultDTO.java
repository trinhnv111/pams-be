package com.smart.common.approval_process.model.dto;

import com.alibaba.fastjson2.annotation.JSONField;
import com.smart.client.utils.DateUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MOfficeResultDTO {
    private Long refId;
    private Long refType;
    private String approveType;
    private Long approveStatus;
    private String approver;

    @JSONField(format = DateUtils.FORMAT_DATE_FORMAT_TIME_ZONE_7_PLUS)
    private Date approvedDate;

    private String comment;
    private Long idMO;
    private Long attachmentIdSignature;
    private AdmAttachmentDTO attachmentSignature;
}
