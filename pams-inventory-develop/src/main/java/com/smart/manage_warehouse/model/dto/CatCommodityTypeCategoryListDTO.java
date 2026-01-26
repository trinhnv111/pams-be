package com.smart.manage_warehouse.model.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;
import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.Status;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CatCommodityTypeCategoryListDTO {

    Integer commodityTypeCategoryId;
    String code;                    // Mã hàng hoá cấp 2
    String nameLevel3;              // Tên HHVT cấp 2 (Level = 3)
    String nameCardPortal;          // Tên card portal
    String nameLevel2;              // Tên HHVT cấp 1 (Level = 2)
    String nameGroupLevel1;         // Tên nhóm HHVT (Level = 1)
    String cardGroup;               // Nhóm thẻ
    String cardIssuer;              // Tổ chức phát hành thẻ
    String productLine;             // Quốc tế/ Nội địa
    String cardRank;                // Hạng thẻ
    String cardLine;                // Dòng thẻ
    String department;              // Khối
    String personalizedPrintingLocation; // Nơi cá thể hoá
    String personalizedPrintingMethod;   // Hình thức cá thể hoá
    Status status;                  // Trạng thái hàng hoá
    ApprovalStatus approvalStatus;
    LocalDateTime createdDTG;
    String createdBy;
    Integer parentID;
}
