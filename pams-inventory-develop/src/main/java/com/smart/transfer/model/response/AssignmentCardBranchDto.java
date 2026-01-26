package com.smart.transfer.model.response;

import com.smart.transfer.entity.TransferCommodityTypeCategory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AssignmentCardBranchDto {
    private String warehouseId;
    private String warehouseName;
    private String nameL1;
    private String cardGroup;
    private String nameL2;
    private String unit;
    private Long dcQuantityTransfer;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private Integer dcTransferDetailsID;
    private String inventoryIDStr;

    public AssignmentCardBranchDto(AssignmentCardBranch input) {
        this.warehouseId = input.getWarehouseId();
        this.warehouseName = input.getWarehouseName();
        this.nameL1 = input.getNameL1();
        this.cardGroup = input.getCardGroup();
        this.nameL2 = input.getNameL2();
        this.unit = input.getUnit();
        this.dcQuantityTransfer = input.getDcQuantityTransfer();
        this.unitPrice = input.getUnitPrice();
        this.totalAmount = input.getTotalAmount();
        this.dcTransferDetailsID = input.getDcTransferDetailsID();
        this.inventoryIDStr = input.getInventoryIDStr();
    }
}
