package com.smart.manage_warehouse.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CatCommodityTypeCategoryImportDTO {
    String code;                    // Mã hàng hóa cấp 2
    String nameLevel3;              // Tên HHVT cấp 2
    String nameCardPortal;          // Tên card portal
    String nameLevel2;              // Tên HHVT cấp 1
    String codeLevel2;              // Mã HHVT cấp 1
    String cardGroup;               // Nhóm thẻ
    String cardIssuer;              // Tổ chức phát hành thẻ
    String productLine;             // Dòng sản phẩm
    String cardRank;                // Hạng thẻ
    String cardLine;                // Dòng thẻ
    String department;              // Khối
    String personalizedPrintingLocation; // Nơi cá thể hóa
    String personalizedPrintingMethod;   // Hình thức cá thể hóa
    String feeCode;                 // Mã phí
    String productTypeTE66;         // Loại sản phẩm - TE66
    String cardRankTE66;            // Hạng thẻ - TE66
    String cardBlankTE66;           // Phôi thẻ - TE66
    String blankTypeTE66;           // Loại phôi - TE66
    String shortCommodityName;      // Tên hàng hóa rút gọn
    String level2CardHintCode;      // Tên gợi nhớ cho thẻ C2
    Long rowNum;      // Thứ tự trong excels
}
