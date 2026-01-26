package com.smart.warehouse_return.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.smart.common.BaseEntity;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "wh_ReturnReceiptDetail")
public class RrReturnReceiptDetail extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ReturnReceiptDetailID", nullable = false)
    private Integer id;

    @Column(name = "ReturnReceiptID")
    private Integer returnReceiptID;

    @Column(name = "InventoryID")
    private Integer inventoryID;

    @Column(name = "TagID")
    private Integer tagID;

    @Column(name = "CommodityTypeCategoryID")
    private Integer commodityTypeCategoryID;

    @Column(name = "tagReturn")
    private String tagReturn;

    @Column(name = "Code")
    private String code;

    @Column(name = "AssignmentCode")
    private String assignmentCode;

    @Column(name = "Price")
    private BigDecimal price;

    @Column(name = "QuantityReturn")
    private Integer quantityReturn ;

    @Column(name = "Quantity")
    private Integer quantity;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "CommodityCode")
    private String commodityCode;

    @Column(name = "WareHouseID")
    private Integer wareHouseId;

    @Column(name = "GLCode")
    private String glCode;

    @Column(name = "ContractNo")
    private String contractNo;

    @Column(name = "DisposalUsageDetailsId")
    private Integer disposalUsageDetailsId;

    @Column(name = "ReceivingGLCode")
    private String receivingGLCode;

    @Column(name = "PrintLocation")
    private String printLocation;

    @Column(name = "UnitPrice")
    private BigDecimal unitPrice;

    @Column(name = "UnitPublication")
    private BigDecimal unitPublication;

    @Column(name = "PersonalizedPrice")
    private BigDecimal personalizedPrice;
    //huydq - SSV - 05/05 - fix bug cr - begin
    @Column(name = "Reason")
    private String reason;
    //huydq - SSV - 05/05 - fix bug cr - end

}