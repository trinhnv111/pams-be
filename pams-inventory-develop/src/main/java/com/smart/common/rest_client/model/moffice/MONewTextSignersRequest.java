package com.smart.common.rest_client.model.moffice;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.smart.client.validate.constraint.TrimToNullString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MONewTextSignersRequest {
    private Long signLevel;
    private Long signLevelParallel;
    private Long signerOrganizationId;
    @JsonDeserialize(using = TrimToNullString.class)
    private String employeeCode;
    private Long employeeId;
    private Long signImageId;
    private Boolean isSignImage;
}
