package com.smart.report.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "WH_PublicationDetails")
public class RpWhPublicationDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PublicationDetailsID", nullable = false)
    private Integer id;

    @NotNull
    @Column(name = "OrderID", nullable = false)
    private Integer orderID;

    @Size(max = 1024)
    @Nationalized
    @Column(name = "CommodityNameL2", length = 1024)
    private String commodityNameL2;

    @Size(max = 50)
    @Nationalized
    @Column(name = "DisposalType", length = 50)
    private String disposalType;

    @Column(name = "Quantity")
    private Integer quantity;

    @Column(name = "QuantityUsed")
    private Integer quantityUsed;

    @Column(name = "totalPublications")
    private Integer totalPublications;

    @Column(name = "TotalAmount", precision = 18, scale = 4)
    private BigDecimal totalAmount;

    @Size(max = 250)
    @Nationalized
    @Column(name = "CreatedBy", length = 250)
    private String createdBy;

    @Column(name = "CreatedDTG")
    private LocalDateTime createdDTG;

    @Size(max = 250)
    @Nationalized
    @Column(name = "UpdatedBy", length = 250)
    private String updatedBy;

    @Column(name = "UpdatedDTG")
    private LocalDateTime updatedDTG;

    @Size(max = 1024)
    @Nationalized
    @Column(name = "ParentCommodityNameL2", length = 1024)
    private String parentCommodityNameL2;

    @Size(max = 256)
    @Nationalized
    @Column(name = "CostReceivingUnitCode", length = 256)
    private String costReceivingUnitCode;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ReceivingUnit", length = 256)
    private String receivingUnit;

    @Size(max = 256)
    @Nationalized
    @Column(name = "CommodityCodeL2", length = 256)
    private String commodityCodeL2;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ParentCommodityCodeL2", length = 256)
    private String parentCommodityCodeL2;

    @Column(name = "inventoryId")
    private Integer inventoryId;

    @Size(max = 256)
    @Column(name = "ContractNo")
    private String contractNo;

}