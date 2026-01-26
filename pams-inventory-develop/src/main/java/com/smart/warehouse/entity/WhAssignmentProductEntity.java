package com.smart.warehouse.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;
import com.smart.common.enums.ProductType;
import com.smart.common.enums.Status;
import com.smart.common.enums.WarrantyForm;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "wh_AssignmentProduct")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SequenceGenerator(name = "seq_gen", sequenceName = "seq_assignment_product", allocationSize = 1)
public class WhAssignmentProductEntity extends BaseEntity {

    @Id
    @Column(name = "Id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "AssignmentProductID", nullable = false)
    private Long assignmentProductId;


    @Column(name = "AssignmentID")
    private Integer assignmentId;

    @Column(name = "ContractProductID")
    private Integer contractProductId;

    @Column(name = "ProductType")
    @Enumerated(EnumType.ORDINAL)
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
    @Enumerated(EnumType.ORDINAL)
    private WarrantyForm warrantyForm;

    @Column(name = "Quantity")
    private Integer quantity;

    @Column(name = "SerialNumber", columnDefinition = "nvarchar(max)")
    private String serialNumber;

    @Column(name = "Status")
    @Enumerated(EnumType.ORDINAL)
    private Status status;

    @Column(name = "IsEnough")
    private Boolean isEnough;
}