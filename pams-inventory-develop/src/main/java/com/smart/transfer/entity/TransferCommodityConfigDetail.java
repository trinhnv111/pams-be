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
@Table(name = "wh_CommodityConfigDetail")
public class TransferCommodityConfigDetail extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "CommodityConfigID", referencedColumnName = "ID")
    private TransferCommodityConfig commodityConfig;

    @ManyToOne
    @JoinColumn(name = "CommodityID", referencedColumnName = "CommodityTypeCategoryID")
    private TransferCommodityTypeCategory commodity;
}
