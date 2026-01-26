package com.smart.manage_warehouse.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.*;
import lombok.experimental.FieldDefaults;
import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.Status;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CatWarehouseDTO {

    Integer warehouseId;
    String warehouseCode;
    String warehouseManagerCode;
    String warehouseName;
    Integer organizationId;
    Integer parentId;
    String location;
    String warehouseType;
    Integer warehouseManagerId;
    String warehouseManagerName;
    Status status;
    String glCode;
    String inputCode;
    ApprovalStatus approvalStatus;
    LocalDateTime createdDTG;
    String createdBy;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "isSuspend được kiểm soát và xác thực rõ ràng từ UI"
    )
    Boolean isSuspend;

    public CatWarehouseDTO(Integer warehouseId,
                           String warehouseCode,
                           String warehouseName,
                           String location,
                           Integer warehouseManagerId,
                           String warehouseManagerName,
                           ApprovalStatus approvalStatus,
                           LocalDateTime createdDTG,
                           String createdBy,
                           Status status) {
        this.warehouseId = warehouseId;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.location = location;
        this.warehouseManagerId = warehouseManagerId;
        this.warehouseManagerName = warehouseManagerName;
        this.approvalStatus = approvalStatus;
        this.createdDTG = createdDTG;
        this.createdBy = createdBy;
        this.status = status;
    }

    public String getApprovalStatusDescription() {
        return approvalStatus != null ? approvalStatus.getDescription() : "Không xác định";
    }
}
