package com.smart.report.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;
import com.smart.common.BaseEntity;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "wh_TransferDetails")
public class RpTransferDetail extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TransferDetailsID", nullable = false)
    private Integer id;

    @NotNull
    @Column(name = "TransferOrderID", nullable = false)
    private Integer transferOrderID;

    @Column(name = "CommodityTypeCategoryId")
    private Integer commodityTypeCategoryId;

    @Column(name = "QuantityOrder")
    private Integer quantityOrder;

    @Column(name = "QuantityTransfer")
    private Integer quantityTransfer;

    @Column(name = "Status")
    private Integer status;

    @Size(max = 255)
    @Nationalized
    @Column(name = "ReceivingUnits")
    private String receivingUnits;

    @Size(max = 255)
    @Nationalized
    @Column(name = "CostReceivingUnits")
    private String costReceivingUnits;

    @Column(name = "IssueDate")
    private Instant issueDate;

    @Column(name = "InventoryId")
    private Integer inventoryId;

}