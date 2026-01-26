package com.smart.warehouse_return.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;
import com.smart.common.enums.ProductType;
import com.smart.common.enums.Status;
import com.smart.common.enums.StatusConverter;
import com.smart.common.enums.WarrantyForm;
import com.smart.warehouse.entity.WhAssignmentEntity;
import com.smart.warehouse.entity.WhCommodityTypeCategoryEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "wh_AssignmentProduct")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SequenceGenerator(name = "seq_gen", sequenceName = "seq_assignment_product", allocationSize = 1)
public class RrAssignmentProduct extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AssignmentProductID")
    private Integer assignmentProductId;

    @Column(name = "AssignmentID")
    private Integer assignmentId;

    @Column(name = "ContractProductID")
    private Integer contractProductId;

    @Column(name = "ProductType")
    @Convert(converter = StatusConverter.class)
    private ProductType productType;

    @Column(name = "CommodityTypeCategoryIDL1")
    private Long commodityTypeCategoryIdL1;

    @Column(name = "CommodityNameL1", length = 1024)
    private String commodityNameL1;

    @Column(name = "CommodityCodeL1", length = 256)
    private String commodityCodeL1;

    @Column(name = "CommodityTypeCategoryIDL2")
    private Long commodityTypeCategoryIdL2;

    @Column(name = "CommodityNameL2", length = 1024)
    private String commodityNameL2;

    @Column(name = "CommodityCodeL2", length = 256)
    private String commodityCodeL2;

    @Column(name = "AssetCode", length = 512)
    private String assetCode;

    @Column(name = "AssetName", length = 512)
    private String assetName;

    @Column(name = "TotalQuantity")
    private Integer totalQuantity;

    @Column(name = "UnitPrice", precision = 18, scale = 4)
    private BigDecimal unitPrice;

    @Column(name = "VAT", precision = 18, scale = 4)
    private BigDecimal vat;

    @Column(name = "AgencyName", length = 256)
    private String agencyName;

    @Column(name = "YearOfManufacturer")
    private Integer yearOfManufacturer;

    @Column(name = "Manufacturer", length = 256)
    private String manufacturer;

    @Column(name = "WarrantyStartDTG")
    private LocalDateTime warrantyStartDTG;

    @Column(name = "WarrantyEndDTG")
    private LocalDateTime warrantyEndDTG;

    @Column(name = "WarrantyTime")
    private Integer warrantyTime;

    @Column(name = "Address", length = 512)
    private String address;

    @Column(name = "PhoneNumber", length = 128)
    private String phoneNumber;

    @Column(name = "SystemCode", length = 256)
    private String systemCode;

    @Column(name = "WarrantyForm")
    @Convert(converter = StatusConverter.class)
    private WarrantyForm warrantyForm;

    @Column(name = "Quantity")
    private Integer quantity;

    @Column(name = "SerialNumber", columnDefinition = "nvarchar(max)")
    private String serialNumber;

    @Column(name = "Status")
    @Convert(converter = StatusConverter.class)
    private Status status;

    @Column(name = "IsEnough")
    private Boolean isEnough;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AssignmentID", insertable = false, updatable = false)
    private WhAssignmentEntity assignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CommodityTypeCategoryIDL1", insertable = false, updatable = false)
    private WhCommodityTypeCategoryEntity commodityTypeCategoryL1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CommodityTypeCategoryIDL2", insertable = false, updatable = false)
    private WhCommodityTypeCategoryEntity commodityTypeCategoryL2;
}
