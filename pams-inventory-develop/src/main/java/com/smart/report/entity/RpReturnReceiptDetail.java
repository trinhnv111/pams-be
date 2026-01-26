package com.smart.report.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.smart.common.BaseEntity;
import com.smart.receipt.data.entity.inv.InvInventory;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "wh_ReturnReceiptDetail")
public class RpReturnReceiptDetail extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ReturnReceiptDetailID", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ReturnReceiptID")
    private RpReturnReceipt returnReceiptID;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "InventoryID")
    private InvInventory inventoryID;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TagID")
    private RpInventoryTag tagID;

    @Column(name = "QuantityReturn")
    private Integer quantityReturn;

    @Column(name = "Quantity")
    private Integer quantity;

    @Column(name = "Status")
    private Integer status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CommodityTypeCategoryID")
    private RpCommodityTypeCategory commodityTypeCategoryID;

    @Column(name = "TagReturn")
    private Integer tagReturn;

    @Lob
    @Column(name = "Code")
    private String code;

    @Lob
    @Column(name = "AssignmentCode")
    private String assignmentCode;

    @Column(name = "Price", precision = 18, scale = 4)
    private BigDecimal price;

}