package com.smart.warehouse_return.model.dto;

import lombok.*;

import java.math.BigDecimal;

//huydq - SSV - 05/05 - fix bug cr - begin
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseReturnReportDTO {
    private String glCode;
    private String receivingGLCode;
    private String warehouseName;
    private String nameCardPortal;
    private Long quantity;
    private String department;
    private String departmentName;
    private String feeCode;
    private String feeName;
    private BigDecimal totalAmount;

    public WarehouseReturnReportDTO(String glCode, String receivingGLCode, String warehouseName, String nameCardPortal, Long quantity) {
        this.glCode = glCode;
        this.receivingGLCode = receivingGLCode;
        this.warehouseName = warehouseName;
        this.nameCardPortal = nameCardPortal;
        this.quantity = quantity;
    }

    public WarehouseReturnReportDTO(String glCode, String receivingGLCode, String warehouseName, Long quantity) {
        this.glCode = glCode;
        this.receivingGLCode = receivingGLCode;
        this.warehouseName = warehouseName;
        this.quantity = quantity;
    }

    public WarehouseReturnReportDTO(String nameCardPortal, Long quantity) {
        this.nameCardPortal = nameCardPortal;
        this.quantity = quantity;
    }

    public WarehouseReturnReportDTO(Long quantity) {
        this.quantity = quantity;
    }

    public WarehouseReturnReportDTO(String glCode, String receivingGLCode, String warehouseName, String nameCardPortal, Long quantity,
                                    String department, String feeCode) {
        this.glCode = glCode;
        this.receivingGLCode = receivingGLCode;
        this.warehouseName = warehouseName;
        this.nameCardPortal = nameCardPortal;
        this.quantity = quantity;
        this.department = department;
        this.feeCode = feeCode;
    }

    public WarehouseReturnReportDTO(String glCode, String receivingGLCode, String warehouseName, String nameCardPortal, BigDecimal totalAmount,
                                    String department, String feeCode) {
        this.glCode = glCode;
        this.receivingGLCode = receivingGLCode;
        this.warehouseName = warehouseName;
        this.nameCardPortal = nameCardPortal;
        this.totalAmount = totalAmount;
        this.department = department;
        this.feeCode = feeCode;
    }

    public WarehouseReturnReportDTO(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public WarehouseReturnReportDTO(String nameCardPortal, BigDecimal totalAmount) {
        this.nameCardPortal = nameCardPortal;
        this.totalAmount = totalAmount;
    }

    public WarehouseReturnReportDTO(String glCode, String receivingGLCode, String warehouseName, BigDecimal totalAmount) {
        this.glCode = glCode;
        this.receivingGLCode = receivingGLCode;
        this.warehouseName = warehouseName;
        this.totalAmount = totalAmount;
    }
    public WarehouseReturnReportDTO(String nameCardPortal, Double averageUnitPrice) {
        this.nameCardPortal = nameCardPortal;
        this.totalAmount = averageUnitPrice != null ? new BigDecimal(averageUnitPrice) : BigDecimal.ZERO;
    }
}
//huydq - SSV - 05/05 - fix bug cr - end
