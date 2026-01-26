package com.smart.disposal_usage.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.smart.disposal_usage.model.response.OptionSelectBox;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WhPublicationDetailDto {

    private Integer id;
    private Integer publicationDetailsID;
    private Integer orderID;
    private String code;
    private String commodityNameL2;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "disposalType được kiểm soát và xác thực rõ ràng từ UI"
    )
    private String disposalType;
    private Integer quantity;
    private Integer quantityUsed;
    private Integer damagedDuringPackaging;
    private Integer designChanges;
    private Integer others;
    private Integer totalPublications;
    private BigDecimal totalAmount;
    private String createdBy;
    private LocalDateTime createdDTG;
    private String updatedBy;
    private LocalDateTime updatedDTG;
    private String parentCommodityNameL2;
    private String costReceivingUnitCode;
    private String receivingUnit;
    private String commodityCodeL2;
    private String parentCommodityCodeL2;
    private Integer inventoryId;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "contractNo được kiểm soát và xác thực rõ ràng từ UI"
    )
    private String contractNo;
    private BigDecimal unitPrice = BigDecimal.valueOf(0);
    private Integer goodsReceiptNoteDetailID;
    private String warehouseCode;
    private String warehouseName;
    private Long warehouseID;
    private String reasonUsing;
    private String reasonUsingText;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "disposalTypeName được kiểm soát và xác thực rõ ràng từ UI"
    )
    private String disposalTypeName;
    private String errorExcel;
    private Integer exportquantity ;
    private Integer remainQuantity = 0;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "optiondisposalType được kiểm soát và xác thực rõ ràng từ UI"
    )
    private List<OptionSelectBox> optiondisposalType;
    private List<OptionSelectBox> optioncostReceivingUnitCode;
    private List<OptionSelectBox> optionparentCommodityCodeL2;
    private List<OptionSelectBox> optionreasonUsing;
    private List<CommonDto> optionreasonUsingNotFilter;
    private int rowNumber;
    private String totalPublicationsStr;
    private String costReceivingUnitCodeView;

}
