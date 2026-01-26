package com.smart.transfer.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.Column;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;
import com.smart.common.approval_process.model.request.BaseRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InvTransferOrderDTO {

    Integer transferOrderId;

    @Size(max = 50)
    String code;

    Integer fromWarehouseId;

    Integer toWarehouseId;

    @Size(max = 250)
    String createdFullName;

    @Size(max = 256)
    String approverBy;

    @Size(max = 256)
    String approverFullName;

    LocalDateTime approverDTG;

    Integer status;

    Integer saveDraft;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
    LocalDateTime transferOrderDTG;

    @Size(max = 256)
    String organizationName;

    @Size(max = 50)
    String transferType;

    @Size(max = 256)
    String transferBase;

    @Size(max = 500)
    String transferReason;

    String transferCardType;

    // Thêm hai trường mới
    @Size(max = 256)
    String fromOrganization;

    @Size(max = 256)
    String toOrganization;

    @Transient
    List<InvTransferDetailDTO> invTransferDetails;

    @Transient
    String invTransferDetailCode;

    @Transient
    String commonName;

    @Transient
    String warehouseFromLocation;

    @Transient
    String wareHouseFromName;

    @Transient
    String wareHouseToName;

    LocalDateTime createDTG;

    String fromWarehouseName;
    String requestForIssuanceUser;
    String controlledByUser;
    String deptManagerOperationsSupportUser;
    String issuingPartyUser;
    String receivingPartyUser;
    String platformMerchantManagerUser;
    String executiveBoardDigitalOpsCardCenterUser;
    private Integer importFileStatus;
    private String logError;

    // Log tạo dc ngầm lỗi
    private String logErrorCreateDcTransfer;

    // Status tạo dc ngầm lỗi
    private Integer statusSendApproval;

    public InvTransferOrderDTO(Integer transferOrderId, String code, String createdFullName, String organizationName,
                               LocalDateTime createDTG, String transferType, Integer status, String transferCardType,
                               String transferBase) {
        this.transferOrderId = transferOrderId;
        this.code = code;
        this.createdFullName = createdFullName;
        this.organizationName = organizationName;
        this.createDTG = createDTG;
        this.transferType = transferType;
        this.status = status;
        this.transferCardType = transferCardType;
        this.transferBase = transferBase;
    }
    public InvTransferOrderDTO(Integer transferOrderId, String code, String createdFullName, String organizationName, LocalDateTime createDTG, String transferType, Integer status) {
        this.transferOrderId = transferOrderId;
        this.code = code;
        this.createdFullName = createdFullName;
        this.organizationName = organizationName;
        this.createDTG = createDTG;
        this.transferType = transferType;
        this.status = status;
    }
    public InvTransferOrderDTO(Integer transferOrderId, String code, String createdFullName, String toOrganization,String transferBase, LocalDateTime createDTG, Integer status) {
        this.transferOrderId = transferOrderId;
        this.code = code;
        this.createdFullName = createdFullName;
        this.toOrganization = toOrganization;
        this.createDTG = createDTG;
        this.status = status;
        this.transferBase = transferBase;
    }
    public InvTransferOrderDTO(Integer transferOrderId, String code, String createdFullName, String toOrganization,String transferBase, LocalDateTime createDTG, Integer status,String fromWarehouseName) {
        this.transferOrderId = transferOrderId;
        this.code = code;
        this.createdFullName = createdFullName;
        this.toOrganization = toOrganization;
        this.createDTG = createDTG;
        this.status = status;
        this.transferBase = transferBase;
        this.fromWarehouseName = fromWarehouseName;
    }

    public InvTransferOrderDTO(Integer transferOrderId, String code, String createdFullName,
                               String toOrganization,String transferBase, LocalDateTime createDTG,
                               Integer status,String fromWarehouseName, String toWareHouseName) {
        this.transferOrderId = transferOrderId;
        this.code = code;
        this.createdFullName = createdFullName;
        this.toOrganization = toOrganization;
        this.createDTG = createDTG;
        this.status = status;
        this.transferBase = transferBase;
        this.fromWarehouseName = fromWarehouseName;
        this.wareHouseToName = toWareHouseName;
    }



    public InvTransferOrderDTO(String name) {
        this.commonName = name;
    }

    public InvTransferOrderDTO(int i, String s, Object o) {
        this.transferOrderId = i;
        this.code = s;
        this.createdFullName = s;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Request extends BaseRequest {
        String textSearch;

        String transferCode;

        String fromWarehouse;

        String transferBase;

        LocalDate fromDate;

        LocalDate toDate;

        String createdFullName;

        Integer status;

        @SuppressFBWarnings(
                value = "SECSENSITIVEFIELD",
                justification = "isTransfer được kiểm soát và xác thực rõ ràng từ UI"
        )
        Boolean isTransfer;

        // Mkhai
        Long personalizedCard;
        ///  25/04/2025 Mkhai fix bug BEGINNNNNNNN
        Integer fromWarehouseId;
        ///  25/04/2025 Mkhai fix bug ENDDDDDDDD

        Integer screen; // 1 tạo mới 2 sửa - chi tiết

        String transferType;



    }
}

