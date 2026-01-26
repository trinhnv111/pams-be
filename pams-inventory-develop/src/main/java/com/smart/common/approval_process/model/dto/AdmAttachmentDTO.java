package com.smart.common.approval_process.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmAttachmentDTO implements Serializable {

    private Long attachmentId;
    private String fileName;
    private Long refId;
    private Long refType;
    private Long status;
    private String description;
    private String createdBy;
    private Date createdDtg;
    private String updatedBy;
    private Date updatedDtg;
    private String refCode;
    private Long fileSize;
    private String displayName;
    private String contentType;
    private String ecmItemId;
    private String customerIdCard;
    private Long statusOcr;
    private String IdRequestOcr;
    private String IdResponseOcr;
    private String originalEcmItemId;
    private String attachmentType;

}