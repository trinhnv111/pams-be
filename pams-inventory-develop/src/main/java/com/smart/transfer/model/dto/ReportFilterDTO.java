package com.smart.transfer.model.dto;

import lombok.*;
import com.smart.transfer.entity.TransferCommon;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportFilterDTO {
    private List<TransferCommon> typeInputForm;
    private List<TransferCommon> listTransferType;
    private List<InvTransferOrderDTO> listCreatedFullName;
    private List<DcTransferOrderDTO> listCreatedBy;
    private List<InvTransferOrderDTO> listFromWarehouse;
}
