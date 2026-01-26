package com.smart.transfer.model.dto;

import jakarta.persistence.Column;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.LocalDateTime;
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper=false)
public class TransferOrderDTO implements Serializable {
    private Integer transferOrderId;
    private String code;
    private Integer fromWarehouseId;
    private Integer toWarehouseId;
    private Integer createdByID;
    private String createdFullName;
    private String approverBy;
    private String approverFullName;
    private LocalDateTime approverDTG;
    private Integer status;
    private Integer saveDraft;
    private LocalDateTime transferOrderDTG;
    private String organizationName;
    private String transferType;
    private String transferBase;
    private String transferReason;
    private String transferCardType;
    private String fromOrganization;
    private String toOrganization;
    private Integer deleted;
    private Integer version;
    private String createdBy;
    private LocalDateTime createdDTG;
    private String updatedBy;
    private LocalDateTime updatedDTG;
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

    // Log tạo dc ngầm lỗi
    private String logErrorCreateDcTransfer;

    // Status tạo dc ngầm lỗi
    private Integer statusSendApproval;

}
