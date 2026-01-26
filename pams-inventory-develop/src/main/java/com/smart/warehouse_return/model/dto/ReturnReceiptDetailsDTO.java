package com.smart.warehouse_return.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReturnReceiptDetailsDTO {
    Integer index;
    Integer returnReceiptId;
    Integer returnReceiptDetailId;
    String glCode;
    String tagReturn;
    String nameCardPortal;
    String commodityCode;
    String name;
    Integer wareHouseId;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "contractNo được kiểm soát và xác thực rõ ràng từ UI"
    )
    String contractNo;
    Integer quantityExport;
    Integer quantityReturn;
    BigDecimal price;
    Integer orderId;
    String receivingGLCode;
    String printLocation;
    BigDecimal unitPrice;
    BigDecimal unitPublication;
    BigDecimal personalizedPrice;
    String reason;
    Boolean existsInExport;
    String errorMessage;
    String printLocationInput;
    Map<Integer, List<String>> errorMap;

    public String getPrintLocationInput() {
        return printLocationInput;
    }

    public void setPrintLocationInput(String printLocationInput) {
        this.printLocationInput = printLocationInput;
    }
    public ReturnReceiptDetailsDTO(
            Integer returnReceiptDetailId,
            Integer returnReceiptId,
            String glCode,
            String tagReturn,
            String nameCardPortal,
            String commodityCode,
            String name,
            String contractNo,
            Integer quantityExport,
            Integer quantityReturn,
            BigDecimal price,
            Integer orderId,
            String receivingGLCode,
            String printLocation,
            BigDecimal unitPrice,
            BigDecimal unitPublication,
            BigDecimal personalizedPrice,
            String reason,
            Boolean existsInExport,
            Integer wareHouseId) {
        this.returnReceiptDetailId = returnReceiptDetailId;
        this.returnReceiptId = returnReceiptId;
        this.glCode = glCode;
        this.tagReturn = tagReturn;
        this.nameCardPortal = nameCardPortal;
        this.commodityCode = commodityCode;
        this.name = name;
        this.contractNo = contractNo;
        this.quantityExport = quantityExport;
        this.quantityReturn = quantityReturn;
        this.price = price;
        this.orderId = orderId;
        this.receivingGLCode = receivingGLCode;
        this.printLocation = printLocation;
        this.unitPrice = unitPrice;
        this.unitPublication = unitPublication;
        this.personalizedPrice = personalizedPrice;
        this.reason = reason;
        this.existsInExport = existsInExport;
        this.wareHouseId = wareHouseId;
    }
}