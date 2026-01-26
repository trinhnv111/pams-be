package com.smart.report.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;
import com.smart.common.BaseEntity;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "wh_DisposalUsageOrders")
public class RpDisposalUsageOrder extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "OrderID", nullable = false)
     Integer id;

    @Size(max = 50)
    @Nationalized
    @Column(name = "Code", length = 50)
     String code;

    @Size(max = 256)
    @Nationalized
    @Column(name = "RequestingUnit", length = 256)
     String requestingUnit;

    @Size(max = 500)
    @Nationalized
    @Column(name = "Explanation", length = 500)
     String explanation;

    @Size(max = 20)
    @Nationalized
    @Column(name = "WarehouseType", length = 20)
     String warehouseType;

    @Size(max = 256)
    @Nationalized
    @Column(name = "RecommendationSource", length = 256)
    private String recommendationSource;

    @Column(name = "CreatedByID")
    private Integer createdByID;

    @Size(max = 250)
    @Nationalized
    @Column(name = "CreatedFullName", length = 250)
    private String createdFullName;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ApproverBy", length = 256)
    private String approverBy;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ApproverFullName", length = 256)
    private String approverFullName;

    @Column(name = "ApproverDTG")
    private Instant approverDTG;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "SaveDraft")
    private Integer saveDraft;

    @Column(name = "OrderDTG")
    private Instant orderDTG;

    @Column(name = "WarehouseID")
    private Integer warehouseID;

}