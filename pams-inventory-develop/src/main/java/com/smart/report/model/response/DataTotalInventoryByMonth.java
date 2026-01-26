package com.smart.report.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DataTotalInventoryByMonth {
    /// Data thẻ Thường + Thẻ Hi
    private String cardLine;
    private String nameCardPortal;
    private String cardIssuer;
    private String cardIssuerName;
    private String type;
    private String personalizedCard;
    private String location;
    private String error;
    private Long totalQuantityInAppHO;
    private Long totalQuantityInMK;
    private Long totalQuantityInHO;
    private Long totalQuantityError;
    private Long totalQuantityCardBlank;

    /// Data thẻ Trắng
    private String ToWarehouseName;
    private String createdDTG;
    private String commodityCodeL2;
    private Long totalActivePlus;
    private Long totalModernYouth;
    private Long totalJCB;
    private Long totalVisaHi;
    private Long totalPrinterInk;
    private Long totalCardPrinter;


}
