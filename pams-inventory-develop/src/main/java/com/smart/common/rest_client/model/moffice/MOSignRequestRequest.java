package com.smart.common.rest_client.model.moffice;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.smart.client.validate.constraint.TrimToNullString;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MOSignRequestRequest {
    private Long textId;
    @JsonDeserialize(using = TrimToNullString.class)
    private String title;
    private Long areaId;
    @JsonDeserialize(using = TrimToNullString.class)
    private String description;
    private Long typeId;
    @JsonDeserialize(using = TrimToNullString.class)
    private String code;
    @JsonProperty("sTypeId")
    private Long sTypeId;
    private Long priorityId;
    private Long cvPriorityReasonId;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "autoPromulgateText được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean autoPromulgateText;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "autoSendText được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean autoSendText;
    private MONewTextAutoSendRequest autoSendTextData;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "parallelSign được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean parallelSign;
    private Long promulgatorId;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "isReadyToSubmit được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean isReadyToSubmit;
    @JsonDeserialize(using = TrimToNullString.class)
    private String channelCode;
    private Long mediaType;
    private List<MONewTextSignersRequest> newTextSigners;
    private List<MOFileCommonUploadRequest> files;
    private List<MOFileCommonUploadRequest> uploadedFiles;
}
