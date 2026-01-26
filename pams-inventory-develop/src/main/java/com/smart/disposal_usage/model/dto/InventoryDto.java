package com.smart.disposal_usage.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.smart.disposal_usage.model.response.OptionSelectBox;
import com.smart.transfer.entity.DcTransferDetailsPublicationEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class InventoryDto {

    private Integer inventoryId;

    private Long commodityTypeCategoryID;

    private Integer wareHouseID;

    private String warehouseCode;

    private String warehouseName;

    private Integer goodsReceiptNoteDetailID;

    private Long commodityTypeCategoryIDL1;

    private String commodityNameL1;

    private String commodityCodeL1;

    private Long commodityTypeCategoryIDL2;

    private String commodityNameL2;

    private String commodityCodeL2;

    private Integer quantity = 0;

    private Integer exportquantity = 0;

    private BigDecimal unitPrice = BigDecimal.valueOf(0);

    private BigDecimal totalAmount = BigDecimal.valueOf(0);

    private String idCard;

    private Integer amount = 0;

    private String content;

    private String contentText;

    private List<OptionSelectBox> optiondisposalType;

    private List<OptionSelectBox> optioncostReceivingUnitCode;

    private List<OptionSelectBox> optioncontent;

    private List<CommonDto> optioncontentNotFilter;

    private String commodityCodeL0;

    private List<InventoryDto> parents;
    private List<InventoryDto> parentFilter;

    private Integer remainQuantity = 0;

    private Integer active;

    private List<OptionSelectBox> optionparentCommodityCodeL2;

    private BigInteger personalizedPrice;


    public InventoryDto(Integer inventoryId,String commodityCodeL0,
                        Integer quantity,Integer exportquantity,
                        BigDecimal unitPrice, String commodityNameL1,
                        String commodityCodeL1, String commodityNameL2,
                        String commodityCodeL2,Long commodityTypeCategoryID,
                        Integer quantityUsed, Integer goodsReceiptNoteDetailID,
                        String inventoryParentId) {
        this.inventoryId = inventoryId;
        this.commodityCodeL0 = commodityCodeL0;
        this.quantity = quantity;
        this.exportquantity = exportquantity;
        this.unitPrice =unitPrice;
        this.commodityNameL1 = commodityNameL1;
        this.commodityCodeL1 = commodityCodeL1;
        this.commodityNameL2 = commodityNameL2;
        this.commodityCodeL2 = commodityCodeL2;
        this.commodityTypeCategoryID = commodityTypeCategoryID;
        this.quantityUsed = quantityUsed;
        this.goodsReceiptNoteDetailID = goodsReceiptNoteDetailID;
        this.inventoryParentId = inventoryParentId;

    }

    // data response khi import excel
    private String cardPortal;
    private Integer rowNumber;
    private String errorExcel;
    private Integer quantityUsed;
    private String costReceivingUnitCode;
    private String receivingUnit;
    private Boolean withPublication;
    private String createdBy;
    private LocalDateTime createdDTG;
    private String updatedBy;
    private LocalDateTime updatedDTG;
    private Integer deleted;
    private String feeCode;
    private String contractNo;
    private Integer disposalQuantity;
    private String tag;
    private String disposalType;
    private Integer defectiveMaterial;
    private Integer damagedPrint;
    private Integer testLiveUatMaterial;
    private Integer totalUsedQuantity;
    private Integer packagingDamage;
    private Integer designChange;
    private Integer other;
    private Integer totalPublications;
    private String totalUsedQuantityStr;

    private Integer idDisposalUsageDetails;

    private String code;

    // data support View
    private String disposalTypeName;
    private String inventoryParentId;

    private Boolean isCheck;
    private Integer totalQuantityWithPublication;
    private BigDecimal totalUnitPricePublication = BigDecimal.valueOf(0);

    private String nameCardPortal;

    private String printLocation; /// HoanNNT SSV - 18/4
    private List<OptionSelectBox> optionprintLocation; /// HoanNNT SSV - 18/4
    private String printLocationText; /// HoanNNT SSV - 18/4
    private Integer activeTag; /// HoanNNT - SSV - 26/04 - fix bugx mantis

    /// Thông tin của ấn phẩm - HoanNNT - SSV - 14/05
    private String commondityConfigCode;
    private BigDecimal ratio;
    private String commonGroupCode;
    private String commonGroupName;
    private String commodityCode;
    /// Thông tin của ấn phẩm khi XD từ DC - HoanNNT - SSV - 22/05 - begin
    private Integer dCTransferDetailsID;
    public InventoryDto(DcTransferDetailsPublicationEntity entity) {
        this.commodityNameL2 = entity.getCommondityName52();
    }
    /// Thông tin của ấn phẩm khi XD từ DC - HoanNNT - SSV - 22/05 - end
    ///  CR_023 - Thêm thông tin customer khi nhận hàng hóa từ điều chuyển
    private String customerName;
    private String customerCode;
    private Integer version;
    private String costReceivingUnitCodeView;
    private Integer indexTagSuportExcel;

}