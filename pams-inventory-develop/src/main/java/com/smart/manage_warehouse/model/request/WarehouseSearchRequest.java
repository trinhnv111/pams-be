package com.smart.manage_warehouse.model.request;

import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.Status;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WarehouseSearchRequest {
    String textSearch;

    String warehouseType;

    String warehouseName;

    String warehouseCode;

    String warehouseAddress;

    Status status;

    ApprovalStatus approvalStatus;

    String createdDTG;

    String createdBy;

    Integer warehouseManagerId;
    String warehouseManagerName;

    // Thay đổi chuỗi sang enum Status
    @JsonSetter("status")
    public void setStatus(String statusValue) {
        if (statusValue != null) {
            this.status = Status.fromValue(Integer.parseInt(statusValue));
        } else {
            this.status = null;
        }
    }

    @JsonSetter("approvalStatus")
    public void setApprovalStatus(String approvalStatusValue) {
        if (approvalStatusValue != null) {
            this.approvalStatus = ApprovalStatus.fromValue(Integer.parseInt(approvalStatusValue));
        } else {
            this.approvalStatus = null;
        }
    }

}


