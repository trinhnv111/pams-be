package com.smart.disposal_usage.model.entity;

import com.smart.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;


import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@SuperBuilder
@NoArgsConstructor
@Table(name = "wh_Inventory")
public class DisposalInventory extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventoryId")
    @EqualsAndHashCode.Include
    private Integer inventoryId;

    @Column(name = "commodityTypeCategoryID")
    private Long commodityTypeCategoryID;

    @Column(name = "wareHouseID")
    private Integer warehouseID;

    @Column(name = "GoodsReceiptNoteDetailID")
    private Integer goodsReceiptNoteDetailID;

    @Column(name = "CommodityTypeCategoryIDL1")
    private Long commodityTypeCategoryIDL1;

    @Column(name = "CommodityNameL1", length = 1024)
    private String commodityNameL1;

    @Column(name = "CommodityCodeL1", length = 256)
    private String commodityCodeL1;

    @Column(name = "CommodityTypeCategoryIDL2")
    private Long commodityTypeCategoryIDL2;

    @Column(name = "CommodityNameL2", length = 1024)
    private String commodityNameL2;

    @Column(name = "CommodityCodeL2", length = 256)
    private String commodityCodeL2;

    @Column(name = "Quantity")
    private Integer quantity;

    @Column(name = "exportquantity")
    private Integer exportquantity;

    @Column(name = "UnitPrice", precision = 18)
    private BigDecimal unitPrice;

    @Column(name = "TotalAmount", precision = 18)
    private BigDecimal totalAmount;

    @Column(name = "InventoryParentId")
    private String inventoryParentId;

    @Column(name = "CommodityCodeL0", length = 256)
    private String commodityCodeL0;

    @Column(name = "active")
    private Integer active;

    /// support việc map lại data entity khi tim an pham di kem
    @Transient
    private String commondityConfigCode;
    @Column(name = "NameCardPortal", length = 256)
    private String nameCardPortal;

    @Transient
    private BigDecimal ratio;

    @Transient
    private BigDecimal exportQuantityDecimal;

    @Transient
    private String commodityCode;

    @Column(name = "InputCode", length = 256)
    private String inputCode;

    @Transient
    private Integer remainQuantity;


}

