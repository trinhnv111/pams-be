package com.smart.warehouse_return.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Table(name = "wh_Inventory")
public class RrInventory extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventoryId")
    private Integer inventoryId;

    @Column(name = "commodityTypeCategoryID")
    private Integer commodityTypeCategoryID;

    @Column(name = "wareHouseID")
    private Integer wareHouseID;

    @Column(name = "GoodsReceiptNoteDetailID")
    private Integer goodsReceiptNoteDetailID;

    @Column(name = "CommodityTypeCategoryIDL1")
    private String commodityTypeCategoryIDL1;

    @Column(name = "CommodityNameL1", length = 1024)
    private String commodityNameL1;

    @Column(name = "CommodityCodeL1", length = 256)
    private String commodityCodeL1;

    @Column(name = "CommodityTypeCategoryIDL2")
    private String commodityTypeCategoryIDL2;

    @Column(name = "CommodityNameL2", length = 1024)
    private String commodityNameL2;

    @Column(name = "CommodityCodeL2", length = 256)
    private String commodityCodeL2;

    @Column(name = "Quantity")
    private Integer quantity;

    @Column(name = "UnitPrice", precision = 18)
    private BigDecimal unitPrice;

    @Column(name = "TotalAmount", precision = 18)
    private BigDecimal totalAmount;

    @Column(name = "InventoryParentId")
    private String inventoryParentId;

    @Column(name = "CommodityCodeL0")
    private String commodityCodeL0;

    @Column(name = "Active")
    private Integer active;

    @Column(name = "exportquantity")
    private Integer exportQuantity;

    @Column(name = "InputCode", length = 256)
    private String inputCode;

    @Column(name = "ReturnReceiptDetailID")
    private Integer returnReceiptDetailID;
}