package com.smart.transfer.entity;

import jakarta.persistence.*;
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
@Table(name = "wh_ComTransfer")
public class TransferComTransfer extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ComTransferID")
    private Integer comTransferId;

    @ManyToOne
    @JoinColumn(name = "TransferDetailsID", referencedColumnName = "TransferDetailsID")
    private TransferTransferDetail transferDetail;

    @ManyToOne
    @JoinColumn(name = "CommodityTypeCategoryID", referencedColumnName = "CommodityTypeCategoryID")
    private TransferCommodityTypeCategory commodityTypeCategory;

    @Column(name = "InventoryID")
    private Integer inventoryId;

    @Column(name = "QuantityTransfer")
    private Integer quantityTransfer;

    @Column(name = "Status")
    private Integer status;
}
