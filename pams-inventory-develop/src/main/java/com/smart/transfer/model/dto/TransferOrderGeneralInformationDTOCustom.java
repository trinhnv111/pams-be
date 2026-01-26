package com.smart.transfer.model.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
public class TransferOrderGeneralInformationDTOCustom {
    private Integer status;
    private String transferType;
    private String transferBaseCommon;
    private String transferBase;
    private String transferCode;
    private String transferReason;
    private LocalDateTime createdDTG;
    private String organizationName;
    private String fromWarehouseName;
    private String toWarehouseName;
    private String transferCardType;
    private String transferCardTypeName;
    private String toOrganization;
    private String fromOrganization;
    private String createdFullName;
    private LocalDateTime transferOrderDTG;

    private String requestForIssuanceUser;
    private String controlledByUser;
    private String deptManagerOperationsSupportUser;
    private String issuingPartyUser;
    private String receivingPartyUser;
    private String platformMerchantManagerUser;
    private String executiveBoardDigitalOpsCardCenterUser;

    // 0/null => Đã xử lý xong file/không xử lý file
    // 1 => Đang xử lý file
    // 2 => Lỗi khi đang
    private Integer importFileStatus;
    // Log file lỗi
    private String logError;
    private Integer statusSendApproval;
    private String code;
    // Log tạo dc ngầm lỗi
    private String logErrorCreateDcTransfer;
    private String transferTypeCode;

}
