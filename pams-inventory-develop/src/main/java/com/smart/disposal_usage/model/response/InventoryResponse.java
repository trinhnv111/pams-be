package com.smart.disposal_usage.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import com.smart.common.enums.BaseDTO;

import java.math.BigDecimal;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponse extends BaseDTO {

    private Integer inventoryId;

    private Integer commodityTypeCategoryID;

    private Integer wareHouseID;

    private Integer goodsReceiptNoteDetailID;

    private Integer commodityTypeCategoryIDL1;

    private String commodityNameL1;

    private String commodityCodeL1;

    private Integer commodityTypeCategoryIDL2;

    private String commodityNameL2;

    private String commodityCodeL2;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal totalAmount;

    private String feeCode;

    private String contractNo;
}