package com.smart.disposal_usage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.smart.disposal_usage.model.entity.DisposalWhPublicationDetail;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor

public class PublicationDetailLiquidationDto {

    private Integer id;
    private Integer orderID;
    private String code;
    private String commodityNameL2;
    private String disposalType;
    private Integer quantity;
    private Integer exportQuantity;
    private Integer quantityUsed;
    private Integer damagedDuringPackaging;
    private Integer designChanges;
    private Integer others;
    private Integer totalPublications;
    private BigDecimal totalAmount;
    private String createdBy;
    private LocalDateTime createdDTG;

    private String parentCommodityNameL2;
    private String costReceivingUnitCode;
    private String receivingUnit;
    private String commodityCodeL2;
    private String parentCommodityCodeL2;
    private Integer inventoryId;
    private String contractNo;
    private BigDecimal unitPrice = BigDecimal.valueOf(0);
    private Integer goodsReceiptNoteDetailID;
    private Long warehouseId;
    private String warehouseName;
    private String warehouseCode;


    public  PublicationDetailLiquidationDto(DisposalWhPublicationDetail disposalWhPublicationDetail){
        this.id = disposalWhPublicationDetail.getId();
        this.orderID = disposalWhPublicationDetail.getOrderID();
        this.commodityNameL2 = disposalWhPublicationDetail.getCommodityNameL2();
        this.disposalType = disposalWhPublicationDetail.getDisposalType();
        this.quantity = disposalWhPublicationDetail.getQuantity();
        this.quantityUsed = disposalWhPublicationDetail.getQuantityUsed();
        this.totalPublications = disposalWhPublicationDetail.getTotalPublications();
        this.totalAmount = disposalWhPublicationDetail.getTotalAmount();
        this.createdBy = disposalWhPublicationDetail.getCreatedBy();
        this.createdDTG = disposalWhPublicationDetail.getCreatedDTG();
        this.parentCommodityNameL2 = disposalWhPublicationDetail.getParentCommodityNameL2();
        this.costReceivingUnitCode = disposalWhPublicationDetail.getCostReceivingUnitCode();
        this.receivingUnit = disposalWhPublicationDetail.getReceivingUnit();
        this.commodityCodeL2 = disposalWhPublicationDetail.getCommodityCodeL2();
        this.parentCommodityCodeL2 = disposalWhPublicationDetail.getParentCommodityCodeL2();
        this.inventoryId = disposalWhPublicationDetail.getInventoryId();
        this.contractNo = disposalWhPublicationDetail.getContractNo();
        this.unitPrice = disposalWhPublicationDetail.getUnitPrice();
        this.warehouseId = disposalWhPublicationDetail.getWarehouseID();
        this.code = disposalWhPublicationDetail.getCode();
    }

    public  PublicationDetailLiquidationDto(IPublicationDetails disposalWhPublicationDetail){
        this.id = disposalWhPublicationDetail.getPublicationDetailsID();
        this.commodityNameL2 = disposalWhPublicationDetail.getCommodityNameL2();
        this.disposalType = disposalWhPublicationDetail.getDisposalType();
        this.quantity = disposalWhPublicationDetail.getQuantity();
        this.exportQuantity = disposalWhPublicationDetail.getExportQuantity();
        this.quantityUsed = disposalWhPublicationDetail.getQuantityUsed();
        this.damagedDuringPackaging = disposalWhPublicationDetail.getDamagedDuringPackaging();
        this.designChanges = disposalWhPublicationDetail.getDesignChanges();
        this.others = disposalWhPublicationDetail.getOthers();
        this.totalPublications = disposalWhPublicationDetail.getTotalPublications();
        this.parentCommodityNameL2 = disposalWhPublicationDetail.getParentCommodityNameL2();
        this.costReceivingUnitCode = disposalWhPublicationDetail.getCostReceivingUnitCode();
        this.receivingUnit = disposalWhPublicationDetail.getReceivingUnit();
        this.commodityCodeL2 = disposalWhPublicationDetail.getCommodityCodeL2();
        this.parentCommodityCodeL2 = disposalWhPublicationDetail.getParentCommodityCodeL2();
        this.inventoryId = disposalWhPublicationDetail.getInventoryId();
        this.contractNo = disposalWhPublicationDetail.getContractNo();
        this.unitPrice = disposalWhPublicationDetail.getUnitPrice();
        this.warehouseId = disposalWhPublicationDetail.getWarehouseID();
        this.warehouseName =   disposalWhPublicationDetail.getWarehouseName();
        this.warehouseCode = disposalWhPublicationDetail.getWarehouseCode();
        this.code = disposalWhPublicationDetail.getCode();
    }

}
