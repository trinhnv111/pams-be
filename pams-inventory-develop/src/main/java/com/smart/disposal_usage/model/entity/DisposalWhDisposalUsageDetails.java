package com.smart.disposal_usage.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "wh_DisposalUsageDetails")
public class DisposalWhDisposalUsageDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "OrderID", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Nationalized
    @Column(name = "Code", length = 50)
    private String code;

    @Column(name = "CommodityTypeCategoryID")
    private Long commodityTypeCategoryID;

    @Column(name = "WarehouseID")
    private Integer warehouseID;

    @Column(name = "inventoryId")
    private Integer inventoryId;

    @Column(name = "CommodityTypeCategoryIDL1")
    private Integer commodityTypeCategoryIDL1;

    @Size(max = 1024)
    @Nationalized
    @Column(name = "CommodityNameL1", length = 1024)
    private String commodityNameL1;

    @Size(max = 256)
    @Nationalized
    @Column(name = "CommodityCodeL1", length = 256)
    private String commodityCodeL1;

    @Column(name = "CommodityTypeCategoryIDL2")
    private Integer commodityTypeCategoryIDL2;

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
    private Boolean withPublication;

    @Size(max = 256)
    @Nationalized
    @Column(name = "CreatedBy", length = 256)
    private String createdBy;

    @Column(name = "CreatedDTG")
    private LocalDateTime createdDTG;

    @Size(max = 50)
    @Nationalized
    @Column(name = "UpdatedBy", length = 50)
    private String updatedBy;

    @Column(name = "UpdatedDTG")
    private LocalDateTime updatedDTG;

    @Column(name = "Deleted")
    private Integer deleted;

    @Size(max = 255)
    @ColumnDefault("NULL")
    @Column(name = "Codefee")
    private String codeFee;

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

    @Column(name = "CommodityCodeL0", length = 256)
    private String commodityCodeL0;

    @Column(name = "totalUnitPricePublication", precision = 18, scale = 4)
    private BigDecimal totalUnitPricePublication;

    @Column(name = "WarehouseCode", length = 50)
    private String warehouseCode;

    @Column(name = "WarehouseName", length = 200)
    @Nationalized
    private String warehouseName;

    @Column(name = "PersonalizedPrice")
    private BigInteger personalizedPrice;

    /// support việc map lại data entity khi lưu lượng lớn từi excel
    @Transient
    private Integer rowNumber;

    @Column(name = "PrintLocation", length = 200)
    private String printLocation;

    @Column(name = "DCTransferDetailsID")/// HoanNNT SSV - 22/05
    private Integer dCTransferDetailsID;

    ///  CR_023 - Thêm thông tin customer khi nhận hàng hóa từ điều chuyển
    @Column(name = "customerName", length = 256)
    @Nationalized
    private String customerName;

    @Column(name = "customerCode", length = 256)
    private String customerCode;

}