package com.smart.common.rest_client.model.moffice;

import com.smart.client.validate.annotation.ValidInteger;
import com.smart.common.approval_process.model.dto.ExternalApprovalRequestDTO;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BaseMoRequest {
    private ItgMofficeApprovalRequest moRequest;
    private ExternalApprovalRequestDTO exRequest;

    @ValidInteger(lsValue = {"1", "2"})
    @NotNull
    private Integer type;
}
