package com.smart.transfer.model.dto;


import jakarta.persistence.Transient;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InvTransferDetailDTO {

    Integer id;

    Integer transferOrderID;

//    String inventoryID;

    Integer commodityTypeCategory;

    Integer quantityOrder;

    Integer quantityTransfer;

    Integer status;

    String commodityTypeCategoryCode;

    String commodityTypeCategoryName;

    String commodityTypeCategoryUnit;

    Integer deleted;

    Integer commodityTypeCategoryParentId;

    String commodityTypeCategoryParentName;

    String commodityTypeCategoryCardGroup;

    @Transient
    Integer sumQuantity;

    public InvTransferDetailDTO(Integer id, Integer transferOrderID, Integer commodityTypeCategory, Integer quantityOrder, Integer quantityTransfer, Integer status, String commodityTypeCategoryCode, String commodityTypeCategoryName, String commodityTypeCategoryUnit, Integer deleted, Integer commodityTypeCategoryParentId, String commodityTypeCategoryCardGroup) {
        this.id = id;
        this.transferOrderID = transferOrderID;
        this.commodityTypeCategory = commodityTypeCategory;
        this.quantityOrder = quantityOrder;
        this.quantityTransfer = quantityTransfer;
        this.status = status;
        this.commodityTypeCategoryCode = commodityTypeCategoryCode;
        this.commodityTypeCategoryName = commodityTypeCategoryName;
        this.commodityTypeCategoryUnit = commodityTypeCategoryUnit;
        this.deleted = deleted;
        this.commodityTypeCategoryParentId = commodityTypeCategoryParentId;
        this.commodityTypeCategoryCardGroup = commodityTypeCategoryCardGroup;
    }

    public InvTransferDetailDTO(int i, String codeA) {
    }
}
