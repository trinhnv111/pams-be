package com.smart.common.rest_client.model.moffice;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.smart.client.validate.constraint.TrimToNullString;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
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
public class ItgMofficeApprovalRequest {
    private Long id;

    @NotNull
    private Long refId;
    private Long refType;
    @JsonDeserialize(using = TrimToNullString.class)
    private String requestContent;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "requestContentObject được kiểm soát và xác thực rõ ràng từ UI"
    )
    private MOSignRequestRequest requestContentObject;
    private Long status;
    private Date requestDtg;
    private Date completedDtg;
    @JsonDeserialize(using = TrimToNullString.class)
    private String transCode;
    @JsonDeserialize(using = TrimToNullString.class)
    private String requestedBy;
    @JsonDeserialize(using = TrimToNullString.class)
    private String ecmMetadata;
    @JsonDeserialize(using = TrimToNullString.class)
    private String comment;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "isApprove được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean isApprove;

    @JsonDeserialize(using = TrimToNullString.class)
    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "requestKey được kiểm soát và xác thực rõ ràng từ UI"
    )
    private String requestKey;

    @JsonDeserialize(using = TrimToNullString.class)
    private String requestedFileName;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "issueByEmployeeId được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Long issueByEmployeeId;
    @JsonDeserialize(using = TrimToNullString.class)
    private String logContent;
    @JsonDeserialize(using = TrimToNullString.class)
    private String approvalProfile;
    @JsonDeserialize(using = TrimToNullString.class)
    private String idMO;
}
