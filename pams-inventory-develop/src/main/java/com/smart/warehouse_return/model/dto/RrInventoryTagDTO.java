package com.smart.warehouse_return.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.BigInteger;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RrInventoryTagDTO {
    private Integer id;
    private Integer inventoryID;
    private String tag;
    private String status;

    // nơi in
    private String printLocation;

    // phí ấn phẩm
    private BigDecimal unitPricePublication;
    private BigInteger personalizedPrice;
    private String customerName;
    private String customerCode;
    private Integer disposalUsageDetailsId;

}