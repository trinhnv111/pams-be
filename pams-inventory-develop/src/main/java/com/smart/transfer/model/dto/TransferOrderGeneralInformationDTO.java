package com.smart.transfer.model.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDateTime;

public interface TransferOrderGeneralInformationDTO {
    Integer getStatus();
    String getTransferType();
    String getTransferBaseCommon();
    String getTransferBase();
    String getTransferCode();
    String getTransferReason();
    LocalDateTime getCreatedDTG();
    String getOrganizationName();
    String getFromWarehouseName();
    String getToWarehouseName();
    String getTransferCardType();
    String getTransferCardTypeName();
    String getToOrganization();
    String getFromOrganization();
    String getCreatedFullName();
    LocalDateTime getTransferOrderDTG();
    
    String getRequestForIssuanceUser();
    String getControlledByUser();
    String getDeptManagerOperationsSupportUser();
    String getIssuingPartyUser();
    String getReceivingPartyUser();
    String getPlatformMerchantManagerUser();
    String getExecutiveBoardDigitalOpsCardCenterUser();

    // 0/null => Đã xử lý xong file/không xử lý file
    // 1 => Đang xử lý file
    // 2 => Lỗi khi đang
    Integer getImportFileStatus();
    // Log file lỗi
    String getLogError();
    String getCode();
    // Log Tạo DC ngầm lỗi
    String getLogErrorCreateDcTransfer();
    String getTransferTypeCode();

    Integer getStatusSendApproval();

}
