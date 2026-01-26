package com.smart.report.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;
import com.smart.common.BaseEntity;
import com.smart.warehouse_return.entity.RrDisposalUsageOrder;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "wh_DisposalUsageDetails")
public class RpDisposalUsageDetail extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "OrderID", nullable = false)
     Integer id;

    @Size(max = 50)
    @Nationalized
    @Column(name = "Code", length = 50)
     String code;

    @Column(name = "CommodityTypeCategoryID")
     Integer commodityTypeCategoryID;

    @Column(name = "WarehouseID")
     Integer warehouseID;

    @Column(name = "CommodityTypeCategoryIDL1")
     Integer commodityTypeCategoryIDL1;

    @Size(max = 1024)
    @Nationalized
    @Column(name = "CommodityNameL1", length = 1024)
     String commodityNameL1;

    @Size(max = 256)
    @Nationalized
    @Column(name = "CommodityCodeL1", length = 256)
     String commodityCodeL1;

    @Column(name = "CommodityTypeCategoryIDL2")
     Integer commodityTypeCategoryIDL2;

    @Size(max = 1024)
    @Nationalized
    @Column(name = "CommodityNameL2", length = 1024)
    private String commodityNameL2;

    @Size(max = 256)
    @Nationalized
    @Column(name = "CommodityCodeL2", length = 256)
    private String commodityCodeL2;

    @Column(name = "Quantity")
    private Integer quantity;

    @Column(name = "QuantityUsed")
    private Integer quantityUsed;

    @Column(name = "UnitPrice", precision = 18, scale = 4)
    private BigDecimal unitPrice;

    @Column(name = "TotalAmount", precision = 18, scale = 4)
    private BigDecimal totalAmount;

    @Size(max = 50)
    @Nationalized
    @Column(name = "CostReceivingUnitCode", length = 50)
    private String costReceivingUnitCode;

    @Size(max = 50)
    @Nationalized
    @Column(name = "ReceivingUnit", length = 50)
    private String receivingUnit;

    @Size(max = 500)
    @Nationalized
    @Column(name = "Content", length = 500)
    private String content;

    @Column(name = "WithPublication", columnDefinition = "tinyint")
    private Short withPublication;

    @Size(max = 255)
    @Column(name = "Codefee")
    private String codefee;

    @Size(max = 255)
    @Column(name = "ContractNo")
    private String contractNo;

    @Column(name = "DisposalQuantity")
    private Integer disposalQuantity;

    @Size(max = 1000)
    @Nationalized
    @Column(name = "Tag", length = 1000)
    private String tag;

    @Size(max = 50)
    @Nationalized
    @Column(name = "DisposalType", length = 50)
    private String disposalType;

    @Column(name = "TotalUsedQuantity")
    private Integer totalUsedQuantity;

    @Column(name = "TotalPublications")
    private Integer totalPublications;

    @Column(name = "inventoryId")
    private Integer inventoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "OrderID", insertable = false, updatable = false)
    private RrDisposalUsageOrder disposalUsageOrder;

}