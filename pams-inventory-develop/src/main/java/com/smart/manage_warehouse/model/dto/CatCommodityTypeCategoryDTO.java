package com.smart.manage_warehouse.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)

public class CatCommodityTypeCategoryDTO {
     Integer commodityTypeCategoryId;
     String code;                    // Mã hàng hoá cấp 2
     String nameLevel3;              // Tên HHVT cấp 2
     String nameCardPortal;          // Tên card portal
     String nameLevel2;              // Tên HHVT cấp 1 (Level = 2)
     String feeCode;                 // Mã phí
     String cardGroup;               // Nhóm thẻ (CM003)
     String cardIssuer;              // Tổ chức phát hành thẻ (CM004)
     String productLine;             // Dòng sản phẩm (CM005) - Loại ghi nợ
     String cardRank;                // Hạng thẻ (CM006)
     String cardLine;                // Dòng thẻ (CM008)
     String department;              // Khối (CM009)
     String personalizedPrintingLocation; // Nơi cá thể hoá (CM019)
     String personalizedPrintingMethod;   // Hình thức cá thể hoá (CM018)
     String productTypeTE66;         // Loại sản phẩm - TE66
     String cardRankTE66;            // Hạng thẻ - TE66
     String cardBlankTE66;           // Phôi thẻ - TE66
     String blankTypeTE66;           // Loại phôi - TE66
     Status status;                  // Trạng thái hàng hoá
     ApprovalStatus approvalStatus;  // Trạng thái phê duyệt
     LocalDateTime createdDTG;
     String createdBy;
     String shortCommodityName;
     String level2CardHintCode;
     private String keyRule;
     private List<FileDTO> listFiles;


     @SuppressFBWarnings(
             value = "SECSENSITIVEFIELD",
             justification = "isSuspend được kiểm soát và xác thực rõ ràng từ UI"
     )
     private Boolean isSuspend = false;
     String codeLevel2;              // MÃ HHVT cấp 1 (Level = 2)
     Integer parentID;
     private Boolean backEdit = false;

     public CatCommodityTypeCategoryDTO(Integer commodityTypeCategoryId, String code, String nameLevel3,
                                        String nameCardPortal, Integer parentID, String feeCode, String cardGroup,
                                        String cardIssuer, String productLine, String cardRank, String cardLine,
                                        String department, String personalizedPrintingLocation,
                                        String personalizedPrintingMethod, String productTypeTE66, String cardRankTE66,
                                        String cardBlankTE66, String blankTypeTE66, Status status,
                                        ApprovalStatus approvalStatus, LocalDateTime createdDTG, String createdBy,
                                        String shortCommodityName, String level2CardHintCode, String keyRule) {
          this.commodityTypeCategoryId = commodityTypeCategoryId;
          this.code = code;
          this.nameLevel3 = nameLevel3;
          this.nameCardPortal = nameCardPortal;
          this.parentID = parentID;
          this.feeCode = feeCode;
          this.cardGroup = cardGroup;
          this.cardIssuer = cardIssuer;
          this.productLine = productLine;
          this.cardRank = cardRank;
          this.cardLine = cardLine;
          this.department = department;
          this.personalizedPrintingLocation = personalizedPrintingLocation;
          this.personalizedPrintingMethod = personalizedPrintingMethod;
          this.productTypeTE66 = productTypeTE66;
          this.cardRankTE66 = cardRankTE66;
          this.cardBlankTE66 = cardBlankTE66;
          this.blankTypeTE66 = blankTypeTE66;
          this.status = status;
          this.approvalStatus = approvalStatus;
          this.createdDTG = createdDTG;
          this.createdBy = createdBy;
          this.shortCommodityName = shortCommodityName;
          this.level2CardHintCode = level2CardHintCode;
          this.keyRule = keyRule;
     }
}

