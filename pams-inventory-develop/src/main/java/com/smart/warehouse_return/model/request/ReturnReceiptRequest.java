package com.smart.warehouse_return.model.request;

import lombok.Getter;
import lombok.Setter;
import com.smart.common.approval_process.model.request.BaseRequest;

@Getter
@Setter
public class ReturnReceiptRequest extends BaseRequest {
    private Integer idCommon;
    private Integer idWarehouse;
    private String returnReason;
    private String commonCode;
    private String commonName;
    private String warehouseName;
    private String warehouseCode;
    private String typeId;
    private String creatorId;
    private Integer id;
    private String code;
    private String warehouseId;
    private String returnBase;
    private String createdDtg;
    private String createdBy;
    private String createdFullName;
    private Integer status;
    private Integer returnReceiptID;
    private String fromCreatedDtg;
    private String toCreatedDtg;

    // ========== Thông tin người ký - Đề nghị hạch toán ==========
    private String proposerName;           // Người đề nghị (1)
    private String unitHeadName;           // Phụ trách đơn vị (2)
    private String directorName;           // Lãnh đạo (3)

    // ========== Thông tin người ký - Bảng kê hoàn phí ==========
    private String feeCreatorName;         // Lập bảng
    private String deputyName;             // Phó phòng
}
