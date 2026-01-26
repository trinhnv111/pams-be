package com.smart.common.rest_client.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MOfficeResponse {

     private Long id;

     private Long refId;

     private Long refType;

     private String requestContent;

     private Long status;

     private Date requestDtg;

     private Date completedDtg;

     private String transCode;

     private String ecmMetadata;

     private String comment;

     private Boolean isApprove;

     private String requestKey;

     private String requestedFileName;

     private Long issueByEmployeeId;

     private String logContent;

     private String approvalProfile;

     private Long idMO;
}
