package com.smart.warehouse_return.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReceiptDetailDTO {

    private Integer id;

    private Integer returnReceiptId;

    private Integer inventoryID;

    private Integer tagID;

    private Integer commodityTypeCategoryId;

    private Integer tagReturn;

    private String code;

    private String assignmentCode;

    private BigDecimal price;

    private Integer quantityReturn;

    private Integer quantity;

    private Integer status;

    private BigDecimal unitPrice;

    @Transient
    private String commodityTypeCategoryCode;
    @Transient
    private String orderCode;

    public ReceiptDetailDTO(Integer id, Integer returnReceiptId, Integer inventoryID, Integer tagID, Integer commodityTypeCategoryId, Integer tagReturn, String code, String assignmentCode, BigDecimal unitPrice, Integer quantityReturn, Integer quantity, Integer status, String commodityTypeCategoryCode) {
        this.id = id;
        this.returnReceiptId = returnReceiptId;
        this.inventoryID = inventoryID;
        this.tagID = tagID;
        this.commodityTypeCategoryId = commodityTypeCategoryId;
        this.tagReturn = tagReturn;
        this.code = code;
        this.assignmentCode = assignmentCode;
        this.unitPrice = unitPrice;
        this.quantityReturn = quantityReturn;
        this.quantity = quantity;
        this.status = status;
        this.commodityTypeCategoryCode = commodityTypeCategoryCode;
    }
}

