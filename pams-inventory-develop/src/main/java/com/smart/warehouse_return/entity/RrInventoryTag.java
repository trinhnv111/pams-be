package com.smart.warehouse_return.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.smart.common.BaseEntity;

import java.math.BigDecimal;
import java.math.BigInteger;

@Getter
@Setter
@Entity
@Table(name = "wh_InventoryTags")
public class RrInventoryTag extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TagID", nullable = false)
    private Integer id;

    @Column(name = "InventoryID")
    private Integer inventoryID;

    @Column(name = "Tag")
    private String tag;

    @Column(name = "Status")
    private String status;

    // nơi in
    @Column(name = "PrintLocation", length = 128)
    private String printLocation;

    // phí ấn phẩm
    @Column(name = "UnitPricePublication", precision = 18, scale = 4)
    private BigDecimal unitPricePublication;

    @Column(name = "PersonalizedPrice")
    private BigInteger personalizedPrice;

    @Column(name = "customerName")
    private String customerName;

    @Column(name = "customerCode")
    private String customerCode;

    @Column(name = "ReturnReceiptDetailID")
    private Integer returnReceiptDetailID;

}