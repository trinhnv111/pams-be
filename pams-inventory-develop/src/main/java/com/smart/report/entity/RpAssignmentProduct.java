package com.smart.report.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import com.smart.common.BaseEntity;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "wh_AssignmentProduct")
public class RpAssignmentProduct extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AssignmentProductID", nullable = false)
     Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "AssignmentID")
     RpWarehouse assignmentID;

    @Column(name = "ContractProductID")
     Integer contractProductID;

    @Column(name = "ProductType")
     Integer productType;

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
     String commodityNameL2;

    @Size(max = 256)
    @Nationalized
    @Column(name = "CommodityCodeL2", length = 256)
    private String commodityCodeL2;

    @Size(max = 512)
    @Nationalized
    @Column(name = "AssetCode", length = 512)
    private String assetCode;

    @Size(max = 512)
    @Nationalized
    @Column(name = "AssetName", length = 512)
    private String assetName;

    @Column(name = "TotalQuantity")
    private Integer totalQuantity;

    @Column(name = "UnitPrice", precision = 18, scale = 4)
    private BigDecimal unitPrice;

    @Column(name = "VAT", precision = 18, scale = 4)
    private BigDecimal vat;

    @Size(max = 256)
    @Nationalized
    @Column(name = "AgencyName", length = 256)
    private String agencyName;

    @Column(name = "YearOfManufacturer")
    private Integer yearOfManufacturer;

    @Size(max = 256)
    @Nationalized
    @Column(name = "Manufacturer", length = 256)
    private String manufacturer;

    @Column(name = "WarrantyStartDTG")
    private Instant warrantyStartDTG;

    @Column(name = "WarrantyEndDTG")
    private Instant warrantyEndDTG;

    @Column(name = "WarrantyTime")
    private Integer warrantyTime;

    @Size(max = 512)
    @Nationalized
    @Column(name = "Address", length = 512)
    private String address;

    @Size(max = 128)
    @Nationalized
    @Column(name = "PhoneNumber", length = 128)
    private String phoneNumber;

    @Size(max = 256)
    @Nationalized
    @Column(name = "SystemCode", length = 256)
    private String systemCode;

    @Column(name = "WarrantyForm")
    private Integer warrantyForm;

    @Column(name = "Quantity")
    private Integer quantity;

    @Nationalized
    @Lob
    @Column(name = "SerialNumber")
    private String serialNumber;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "IsEnough")
    private Boolean isEnough;

}