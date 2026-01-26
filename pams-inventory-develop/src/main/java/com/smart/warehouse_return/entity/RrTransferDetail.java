package com.smart.warehouse_return.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Table(name = "wh_TransferDetails")
public class RrTransferDetail extends BaseEntity {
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TransferOrderID", insertable = false, updatable = false)
    private RrTransferOrder transferOrder;
}