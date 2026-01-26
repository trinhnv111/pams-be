package com.smart.disposal_usage.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.model.entity.DisposalInventory;

import java.math.BigDecimal;
import java.math.BigInteger;

@Data
@NoArgsConstructor
public class GoodsInventoryDTO {

    private Integer id;

    private String code;

    private Integer inventoryId;

    private Integer commodityTypeCategoryID;

    private Integer warehouseID;

    private String warehouseName;

    private String warehouseCode;

    private Integer goodsReceiptNoteDetailID;

    private Integer commodityTypeCategoryIDL1;

    private String commodityNameL1;

    private String commodityCodeL1;

    private Integer commodityTypeCategoryIDL2;

    private String commodityNameL2;

    private String commodityCodeL2;

    private Integer quantity;

    private Integer exportQuantity = 0;

    private BigDecimal unitPrice;

    private BigDecimal publicationPrice;

    private BigDecimal totalAmount;

    private String cardGroup;

    private String cardIssuer;

    private String tag;

    private String receivingUnit;

    private String costReceivingUnitCode;

    private Integer disposalQuantity;

    private String content;

    private DisposalInventory inventory;
    private DisposalCommodityTypeCategory whCommodityTypeCategory;

    private String parentName;

    private Boolean withPublication;
    private BigInteger personalizedPrice;


    public GoodsInventoryDTO(IInventory inventoryProjection) {
        this.inventoryId = inventoryProjection.getInventoryId();
        this.commodityTypeCategoryID =  inventoryProjection.getCommodityTypeCategoryID();
        this.warehouseID = inventoryProjection.getWareHouseID();
        this.goodsReceiptNoteDetailID = inventoryProjection.getGoodsReceiptNoteDetailID();
        this.commodityNameL2 = inventoryProjection.getCommodityNameL2();
        this.commodityCodeL2 = inventoryProjection.getCommodityCodeL2();
        this.quantity = inventoryProjection.getQuantity();
        this.unitPrice = inventoryProjection.getUnitPrice();
        this.publicationPrice = inventoryProjection.getPublicationPrice();
        this.exportQuantity = inventoryProjection.getExportquantity();
        this.cardGroup = inventoryProjection.getCardGroup();
        this.cardIssuer = inventoryProjection.getCardIssuer();
        this.parentName = inventoryProjection.getParentName();
    }
    public GoodsInventoryDTO(IDisposalUsageDetails inventoryProjection) {
        this.inventoryId = inventoryProjection.getInventoryId();
        this.commodityTypeCategoryID =  inventoryProjection.getCommodityTypeCategoryID();
        this.warehouseID = inventoryProjection.getWarehouseID();
        this.goodsReceiptNoteDetailID = inventoryProjection.getGoodsReceiptNoteDetailID();
        this.commodityNameL2 = inventoryProjection.getCommodityNameL2();
        this.commodityCodeL2 = inventoryProjection.getCommodityCodeL2();
        this.quantity = inventoryProjection.getQuantity();
        this.unitPrice = inventoryProjection.getUnitPrice();
        this.publicationPrice = inventoryProjection.getPublicationPrice();
        this.exportQuantity = inventoryProjection.getExportquantity();
        this.cardGroup = inventoryProjection.getCardGroup();
        this.cardIssuer = inventoryProjection.getCardIssuer();
        this.parentName = inventoryProjection.getParentName();
        this.tag = inventoryProjection.getTag();
        this.warehouseName = inventoryProjection.getWarehouseName();
        this.warehouseCode = inventoryProjection.getWarehouseCode();
        this.costReceivingUnitCode = inventoryProjection.getCostReceivingUnitCode();
        this.receivingUnit = inventoryProjection.getReceivingUnit();
        this.disposalQuantity = inventoryProjection.getDisposalQuantity();
        this.withPublication = inventoryProjection.getWithPublication() == 1;
        this.id = inventoryProjection.getOrderID();
        this.code = inventoryProjection.getCode();
        this.cardGroup = inventoryProjection.getCardGroup();
        this.cardIssuer = inventoryProjection.getCardIssuer();
        this.content =inventoryProjection.getContent();
    }
}