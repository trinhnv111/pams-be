package com.smart.disposal_usage.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;


@Data
//@NoArgsConstructor /// HoanNNT - MBB - 23/04
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DisposalUsageDetailsDto {

    private Integer id;
    private Integer idDisposalUsageDetails;
    private String code;
    private Integer commodityTypeCategoryID;
    private Integer warehouseID;
    private String warehouseCode;
    private String warehouseName;
    private Integer commodityTypeCategoryIDL1;
    private String commodityNameL1;
    private String commodityCodeL1;
    private Integer commodityTypeCategoryIDL2;
    private String commodityNameL2;
    private String commodityCodeL2;
    private Integer quantity;
    private Integer exportquantity;
    private Integer quantityUsed;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private String costReceivingUnitCode;
    private String receivingUnit;
    private String content;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "withPublication được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean withPublication;
    private String createdBy;
    private LocalDateTime createdDTG;
    private String updatedBy;
    private LocalDateTime updatedDTG;
    private Integer deleted;
    private String feeCode;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "contractNo được kiểm soát và xác thực rõ ràng từ UI"
    )
    private String contractNo;
    private Integer disposalQuantity;
    private String tag;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "disposalType được kiểm soát và xác thực rõ ràng từ UI"
    )
    private String disposalType;
    private Integer defectiveMaterial;
    private Integer damagedPrint;
    private Integer testLiveUatMaterial;
    private Integer totalUsedQuantity;
    private Integer packagingDamage;
    private Integer designChange;
    private Integer other;
    private Integer totalPublications;
    private String commodityCodeL0;
    private Integer inventoryId;
    private String cardGroup;
    private String cardIssuer;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "isCheck được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean isCheck;
    private String inventoryParentId;
    private Integer remainQuantity ;
    private BigDecimal totalUnitPricePublication;
    private BigInteger personalizedPrice;
    private String printLocation; /// HoanNNT SSV - 18/4
    private Integer dCTransferDetailsID;/// HoanNNT SSV - 22/05

    /// support việc map lại data entity khi lưu lượng lớn từi excel
    private Integer rowNumber;
    /// support việc mapping data khi viết vào excel HoanNNT SSV - 13/05
    private String keyMap; /// HoanNNT SSV - 13/05

    /// HoanNNT - MBB - 23/04 - begin
    public DisposalUsageDetailsDto() {}

    public DisposalUsageDetailsDto(IDisposalUsageDetails inventoryProjection) {
        this.inventoryId = inventoryProjection.getInventoryId();
        this.commodityTypeCategoryID =  inventoryProjection.getCommodityTypeCategoryID();
        this.warehouseID = inventoryProjection.getWarehouseID();
        this.commodityNameL2 = inventoryProjection.getCommodityNameL2();
        this.commodityCodeL2 = inventoryProjection.getCommodityCodeL2();
        this.quantity = inventoryProjection.getQuantity();
        this.unitPrice = inventoryProjection.getUnitPrice();
        this.cardGroup = inventoryProjection.getCardGroup();
        this.cardIssuer = inventoryProjection.getCardIssuer();
        this.tag = inventoryProjection.getTag();
        this.warehouseName = inventoryProjection.getWarehouseName();
        this.warehouseCode = inventoryProjection.getWarehouseCode();
        this.costReceivingUnitCode = inventoryProjection.getCostReceivingUnitCode();
        this.receivingUnit = inventoryProjection.getReceivingUnit();
        this.disposalQuantity = inventoryProjection.getDisposalQuantity();
        this.withPublication = inventoryProjection.getWithPublication() == 1;
        this.code = inventoryProjection.getCode();
        this.cardGroup = inventoryProjection.getCardGroup();
        this.cardIssuer = inventoryProjection.getCardIssuer();
        this.content =inventoryProjection.getContent();
    }
    /// HoanNNT - MBB - 23/04 - end
    ///  CR_023 - Thêm thông tin customer khi nhận hàng hóa từ điều chuyển
    private String customerName;
    private String customerCode;

}

